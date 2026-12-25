import json
import urllib.request
from datetime import datetime
from datetime import timezone, timedelta
from pathlib import Path

now = datetime.now(timezone(timedelta(hours=6)))
date = now.strftime("%d-%m-%Y")

url = f"https://api.aladhan.com/v1/gToH/{date}"

with urllib.request.urlopen(url, timeout=30) as response:
    result = json.loads(response.read().decode("utf-8"))

if result.get("code") != 200:
    raise RuntimeError("হিজরি তারিখ API থেকে পাওয়া যায়নি")

h = result["data"]["hijri"]

data = {
    "gregorianDate": now.strftime("%Y-%m-%d"),
    "hijri": {
        "day": h["day"],
        "month": h["month"]["number"],
        "monthName": h["month"]["en"],
        "monthArabic": h["month"]["ar"],
        "year": h["year"]
    },
    "status": "প্রাথমিক হিসাব",
    "source": "AlAdhan API",
    "updatedAt": now.isoformat()
}

Path("hijri-data.json").write_text(
    json.dumps(data, ensure_ascii=False, indent=2),
    encoding="utf-8"
)

print("হিজরি তারিখ আপডেট হয়েছে:", data["hijri"])
