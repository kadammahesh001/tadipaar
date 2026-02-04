from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form, WebSocket, WebSocketDisconnect
from sqlalchemy.orm import Session
from typing import Annotated, List
import shutil
import os
from . import crud, models, schemas, database

router = APIRouter()

# WebSocket Manager
class ConnectionManager:
    def __init__(self):
        self.active_connections: List[WebSocket] = []

    async def connect(self, websocket: WebSocket):
        await websocket.accept()
        self.active_connections.append(websocket)

    def disconnect(self, websocket: WebSocket):
        self.active_connections.remove(websocket)

    async def broadcast(self, message: str):
        for connection in self.active_connections:
            await connection.send_text(message)

manager = ConnectionManager()

# Dependency
def get_db():
    db = database.SessionLocal()
    try:
        yield db
    finally:
        db.close()

@router.post("/users/", response_model=schemas.UserResponse)
def create_user(user: schemas.UserCreate, db: Session = Depends(get_db)):
    db_user = crud.get_user_by_phone(db, phone_number=user.phone_number)
    if db_user:
        raise HTTPException(status_code=400, detail="Phone number already registered")
    return crud.create_user(db=db, user=user)

@router.get("/users/{user_id}", response_model=schemas.UserResponse)
def read_user(user_id: int, db: Session = Depends(get_db)):
    db_user = crud.get_user(db, user_id=user_id)
    if db_user is None:
        raise HTTPException(status_code=404, detail="User not found")
    return db_user

@router.post("/checkin/", response_model=schemas.CheckinResponse)
async def create_checkin(
    user_id: int = Form(...),
    location_lat: float = Form(...),
    location_lng: float = Form(...),
    image: UploadFile = File(...),
    db: Session = Depends(get_db)
):
    # check user exists
    user = crud.get_user(db, user_id=user_id)
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    # Save image (Proof of Concept: Local storage)
    upload_dir = "uploads"
    os.makedirs(upload_dir, exist_ok=True)
    file_location = f"{upload_dir}/{user_id}_{image.filename}"
    
    with open(file_location, "wb+") as file_object:
        shutil.copyfileobj(image.file, file_object)
    
    # Mock Verification Logic for Phase 0
    # In real imp: Call DeepFace verify(file_location, user.enrollment_photos)
    liveness_score = 0.95 # Mock
    face_match_score = 0.88 # Mock
    is_verified = True # Mock
    
    checkin_data = schemas.CheckinCreate(
        user_id=user_id, 
        location_lat=location_lat, 
        location_lng=location_lng
    )
    
    return crud.create_checkin(
        db=db, 
        checkin=checkin_data, 
        image_path=file_location,
        liveness=liveness_score,
        match=face_match_score,
        verified=is_verified
    )

@router.post("/geofences/", response_model=schemas.GeofenceResponse)
def create_geofence(geofence: schemas.GeofenceCreate, db: Session = Depends(get_db)):
    return crud.create_geofence(db=db, geofence=geofence)

@router.get("/geofences/", response_model=List[schemas.GeofenceResponse])
def read_geofences(skip: int = 0, limit: int = 100, db: Session = Depends(get_db)):
    return crud.get_geofences(db, skip=skip, limit=limit)

@router.post("/geofences/check-breach")
def check_breach(lat: float, lng: float, db: Session = Depends(get_db)):
    """
    Check if a point is inside ANY active geofence.
    For Phase 0: Just checking against all. In real app, check against specific user's assigned geofence.
    """
    from shapely.geometry import Point, Polygon
    
    geofences = crud.get_geofences(db)
    point = Point(lat, lng) # Note: Shapely uses (x, y) -> (lat, lng) depending on projection, usually (long, lat) for GIS but let's stick to simple cartesian for small scale or explicit naming.
    # Standard GeoJSON is (long, lat). Let's assume input is lat, lng.
    # Shapely Point(x, y). If we map lat->x, lng->y consistently it works for simple containment.
    
    # However, standard convention is Point(longitude, latitude)
    site_point = Point(lng, lat)
    
    breaches = []
    
    for fence in geofences:
        # fence.polygon_coords is list of [lat, lng]
        # Convert to [(lng, lat)] for shapely
        poly_coords = [(p[1], p[0]) for p in fence.polygon_coords]
        if len(poly_coords) < 3:
            continue
            
        polygon = Polygon(poly_coords)
        
        is_inside = polygon.contains(site_point)
        
        # Buffer check (Approximate degree to meter conversion? Or just simple Euclidean for Phase 0)
        # For Phase 0 MVP, purely strictly inside/outside polygon
        
        if not is_inside:
            breaches.append({
                "geofence_id": fence.id,
                "name": fence.name,
                "status": "OUTSIDE"
            })
            
    if breaches:
        return {"status": "BREACH", "details": breaches}
    
    if breaches:
        return {"status": "BREACH", "details": breaches}
    
    return {"status": "SAFE", "message": "Inside all assigned zones"}

@router.post("/heartbeat", response_model=schemas.HeartbeatResponse)
def receive_heartbeat(heartbeat: schemas.HeartbeatCreate, db: Session = Depends(get_db)):
    # Log heartbeat (For Phase 1 MVP, just updating user last_known or logging to console)
    # in real app, insert into 'device_logs' table
    
    # Check for violations immediately
    user = crud.get_user(db, heartbeat.user_id)
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    if user.device_id and user.device_id != heartbeat.device_id:
        msg = f"SECURITY ALERT: Device Mismatch for User {user.id}. Expected {user.device_id}, Got {heartbeat.device_id}"
        print(msg)
        # Broadcast to officers (Phase 2 POC: async hack)
        import asyncio
        loop = asyncio.new_event_loop()
        asyncio.set_event_loop(loop)
        # In real FastAPI app, use BackgroundTasks
        # loop.run_until_complete(manager.broadcast(msg)) 
        return {"status": "rejected", "server_timestamp": models.func.now()}

    if heartbeat.is_mock_location or heartbeat.is_rooted:
        msg = f"ALERT: Security Violation from User {heartbeat.user_id} - Mock: {heartbeat.is_mock_location}, Root: {heartbeat.is_rooted}"
        print(msg)
        # manager.broadcast(msg) would be ideal if this func was async
    
    # Update User's last location in DB (Optional, for live map)
    # user = crud.get_user(db, heartbeat.user_id)
    # user.last_lat = heartbeat.location_lat ...
    
    return {
        "status": "accepted",
        "server_timestamp": models.func.now()
        # actually func.now() returns a SQL expression, for Pydantic we need a real datetime or let response_model handle it if mapped.
        # simpler:
    }
    
    # Fix timestamp for return
    from datetime import datetime
    return {"status": "accepted", "server_timestamp": datetime.now()}

@router.post("/auth/bind")
def bind_device(bind_req: schemas.DeviceBind, db: Session = Depends(get_db)):
    user = crud.get_user(db, bind_req.user_id)
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # In real world: Check if already bound, require officer Override, etc.
    user.device_id = bind_req.device_id
    db.commit()
    
    return {"status": "bound", "device_id": user.device_id}

@router.websocket("/ws/alerts")
async def websocket_endpoint(websocket: WebSocket):
    await manager.connect(websocket)
    try:
        while True:
            data = await websocket.receive_text()
            # In a real app, officers might send acknowledgements back
            # await websocket.send_text(f"Message text was: {data}")
            pass
    except WebSocketDisconnect:
        manager.disconnect(websocket)
