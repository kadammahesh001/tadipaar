import requests
import json

BASE_URL = "http://localhost:8000"

def seed():
    print("🌱 Seeding Data for Tadipaar...")

    # 1. Create a Test User
    user_data = {
        "full_name": "Ramesh Pawar",
        "phone_number": "9876543210",
        "device_id": "ANDROID_ID_123" # Matching our Service mock
    }
    
    try:
        r = requests.post(f"{BASE_URL}/users/", json=user_data)
        if r.status_code == 200:
            user = r.json()
            print(f"✅ User Created: {user['full_name']} (ID: {user['id']})")
        elif r.status_code == 400:
            print(f"ℹ️ User already exists.")
        else:
            print(f"❌ Failed to create user: {r.text}")
    except Exception as e:
        print(f"❌ Connection Failed: {e}")
        return

    # 2. Create a Geofence (Pune Station Area)
    geofence_data = {
        "name": "Pune Station Exclusion Zone",
        "case_id": "CASE-2024-001",
        "polygon_coords": [
            [18.528, 73.873], 
            [18.528, 73.875], 
            [18.530, 73.875], 
            [18.530, 73.873],
            [18.528, 73.873] # Closing loop
        ],
        "buffer_meters": 100
    }
    
    r = requests.post(f"{BASE_URL}/geofences/", json=geofence_data)
    if r.status_code == 200:
        print(f"✅ Geofence Created: {geofence_data['name']}")
    else:
        print(f"ℹ️ Geofence creation skipped/failed: {r.text}")

    print("🚀 Seeding Complete!")

if __name__ == "__main__":
    seed()
