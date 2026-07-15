import urllib.request
import json
import urllib.parse

url = "https://api.github.com/search/code?q=extends+WallpaperService+WebView+language:java"
req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
try:
    response = urllib.request.urlopen(req)
    data = json.loads(response.read().decode())
    for item in data.get('items', [])[:3]:
        print(item['html_url'])
except Exception as e:
    print(e)
