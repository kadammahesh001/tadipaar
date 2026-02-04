from sqlalchemy.orm import Session
from . import models, schemas
import json

def get_user(db: Session, user_id: int):
    return db.query(models.User).filter(models.User.id == user_id).first()

def get_user_by_phone(db: Session, phone_number: str):
    return db.query(models.User).filter(models.User.phone_number == phone_number).first()

def create_user(db: Session, user: schemas.UserCreate):
    db_user = models.User(
        full_name=user.full_name,
        phone_number=user.phone_number,
        device_id=user.device_id,
        imei=user.imei
    )
    db.add(db_user)
    db.commit()
    db.refresh(db_user)
    return db_user

def create_checkin(db: Session, checkin: schemas.CheckinCreate, image_path: str, liveness: float, match: float, verified: bool):
    db_checkin = models.Checkin(
        user_id=checkin.user_id,
        location_lat=checkin.location_lat,
        location_lng=checkin.location_lng,
        image_path=image_path,
        liveness_score=liveness,
        face_match_score=match,
        is_verified=verified
    )
    db.add(db_checkin)
    db.commit()
    db.refresh(db_checkin)
    return db_checkin

def create_geofence(db: Session, geofence: schemas.GeofenceCreate):
    db_geofence = models.Geofence(
        name=geofence.name,
        case_id=geofence.case_id,
        polygon_coords=geofence.polygon_coords,
        buffer_meters=geofence.buffer_meters
    )
    db.add(db_geofence)
    db.commit()
    db.refresh(db_geofence)
    return db_geofence

def get_geofences(db: Session, skip: int = 0, limit: int = 100):
    return db.query(models.Geofence).offset(skip).limit(limit).all()
