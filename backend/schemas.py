from pydantic import BaseModel
from typing import List, Optional
from datetime import datetime

class UserBase(BaseModel):
    full_name: str
    phone_number: str
    device_id: Optional[str] = None
    imei: Optional[str] = None

class UserCreate(UserBase):
    pass

class UserResponse(UserBase):
    id: int
    is_active: bool
    created_at: datetime

    class Config:
        from_attributes = True

class CheckinBase(BaseModel):
    location_lat: float
    location_lng: float

class CheckinCreate(CheckinBase):
    user_id: int
    # Image will be handled via UploadFile in the controller, so not strictly validated here as bytes

class CheckinResponse(CheckinBase):
    id: int
    timestamp: datetime
    is_verified: bool
    liveness_score: Optional[float] = None
    face_match_score: Optional[float] = None

    class Config:
        from_attributes = True

class Point(BaseModel):
    lat: float
    lng: float

class GeofenceBase(BaseModel):
    name: str
    case_id: str
    polygon_coords: List[List[float]] # List of [lat, lng]
    buffer_meters: int = 500

class GeofenceCreate(GeofenceBase):
    pass

class GeofenceResponse(GeofenceBase):
    id: int
    is_active: bool

    class Config:
        from_attributes = True

class HeartbeatCreate(BaseModel):
    user_id: int
    device_id: str
    location_lat: float
    location_lng: float
    is_mock_location: bool = False
    is_rooted: bool = False

class HeartbeatResponse(BaseModel):
    status: str
    server_timestamp: datetime

class DeviceBind(BaseModel):
    user_id: int
    device_id: str
