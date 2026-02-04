from sqlalchemy import Column, Integer, String, Boolean, DateTime, Float, ForeignKey, JSON
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
from .database import Base

class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    full_name = Column(String, index=True)
    phone_number = Column(String, unique=True, index=True)
    
    # Biometric data
    face_embedding = Column(JSON, nullable=True) # Stored as list of floats
    enrollment_photos = Column(JSON, nullable=True) # List of file paths/keys
    
    # Device Binding
    device_id = Column(String, nullable=True)
    imei = Column(String, nullable=True)
    
    # Status
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    
    checkins = relationship("Checkin", back_populates="user")

class Checkin(Base):
    __tablename__ = "checkins"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"))
    
    timestamp = Column(DateTime(timezone=True), server_default=func.now())
    location_lat = Column(Float)
    location_lng = Column(Float)
    
    image_path = Column(String)
    
    # Verification Meta
    liveness_score = Column(Float)
    face_match_score = Column(Float)
    is_verified = Column(Boolean, default=False)
    
    user = relationship("User", back_populates="checkins")

class Geofence(Base):
    __tablename__ = "geofences"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String)
    case_id = Column(String, index=True) # Link to external case ID
    
    # Store polygon as list of [lat, lng] points in JSON
    # e.g. [[18.5, 73.8], [18.6, 73.9], ...]
    polygon_coords = Column(JSON) 
    buffer_meters = Column(Integer, default=500)
    
    is_active = Column(Boolean, default=True)
