import requests

API_URL = "https://api.msg91.com/api/v2/sendsms"
AUTH_KEY = "464617A6Yks4Ca689e5717P1"  # Replace with your MSG91 API key

def send_sms(mobiles, message, sender="MSGAPI", route="4", country="91"):
    payload = {
        "sender": sender,
        "route": route,
        "country": country,
        "sms": [{"message": message, "to": mobiles if isinstance(mobiles, list) else [mobiles]}]
    }
    headers = {
        "authkey": AUTH_KEY,
        "Content-Type": "application/json"
    }
    response = requests.post(API_URL, json=payload, headers=headers, timeout=10)
    return response.json()

if __name__ == "__main__":
    resp = send_sms(["919423128249"], "Hello from MSG91! Jay")
    print("Response:", resp)
