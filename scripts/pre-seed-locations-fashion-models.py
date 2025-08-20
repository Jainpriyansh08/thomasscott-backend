import requests
import psycopg2
import json

# --- CONFIGURE THESE ---
DB_HOST = 'localhost'
DB_PORT = 5432
DB_NAME = 'catalogue-ai'
DB_USER = 'admin'
DB_PASS = 'thanks123'

API_URL = "https://openapi.weshop.ai/openapi/v1/agent/info?agentName=aimodel&agentVersion=v1.0"
AUTH_HEADER = "NnkJjotLFoglGgy8ZmJwjHkahOZCBYKs"
# -----------------------

def insert_fashion_model(cur, model):
    model_id = str(model['id'])
    name = model['name']
    image_url = model['image']
    type_ = model['type']
    profile = json.dumps(model.get('profile', {}))
    cur.execute("""
        INSERT INTO fashion_models (fashion_model_id, name, image_url, profile, type)
        VALUES (%s, %s, %s, %s, %s)
        ON CONFLICT (fashion_model_id) DO NOTHING
    """, (model_id, name, image_url, profile, type_))
    # Tags
    for tag in model.get('tags', []):
        cur.execute("""
            INSERT INTO fashion_model_tags (fashion_model_id, tag_name)
            VALUES (%s, %s)
            ON CONFLICT DO NOTHING
        """, (model_id, tag['name']))

def insert_location(cur, loc):
    loc_id = str(loc['id'])
    name = loc['name']
    image_url = loc['image']
    cur.execute("""
        INSERT INTO locations (location_id, name, image_url)
        VALUES (%s, %s, %s)
        ON CONFLICT (location_id) DO NOTHING
    """, (loc_id, name, image_url))
    # Tags
    for tag in loc.get('tags', []):
        cur.execute("""
            INSERT INTO location_tags (location_id, tag_name)
            VALUES (%s, %s)
            ON CONFLICT DO NOTHING
        """, (loc_id, tag['name']))

def main():
    # Step 1: Fetch data from API
    headers = {"Authorization": AUTH_HEADER}
    response = requests.get(API_URL, headers=headers)
    response.raise_for_status()
    data = response.json()['data']

    # Step 2: Connect to DB
    conn = psycopg2.connect(
        host=DB_HOST, port=DB_PORT, dbname=DB_NAME, user=DB_USER, password=DB_PASS
    )
    cur = conn.cursor()

    # Step 3: Insert fashion models
    for model in data['fashionModels']:
        insert_fashion_model(cur, model)

    # Step 4: Insert locations
    for loc in data['locations']:
        insert_location(cur, loc)

    conn.commit()
    cur.close()
    conn.close()
    print("Data import complete.")

if __name__ == '__main__':
    main()