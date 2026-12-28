#!/usr/bin/env python3
"""Seed a dedicated Hat-bodol demonstration instance through its real API.
Never run on a production database. No real personal data or default passwords.
Requires Python 3 and Pillow; random account credentials stay in process memory.
"""
import argparse, http.cookiejar, io, json, secrets, urllib.error, urllib.parse, urllib.request, uuid
from PIL import Image, ImageDraw, ImageFont

p=argparse.ArgumentParser(description=__doc__)
p.add_argument("--base",default="http://127.0.0.1:8080")
p.add_argument("--demo-only",action="store_true",required=True,help="Confirm a dedicated disposable demo deployment")
a=p.parse_args()
u=urllib.parse.urlparse(a.base)
if u.scheme!="https" and u.hostname not in ("localhost","127.0.0.1","::1"):
    p.error("Remote targets must use HTTPS")
base=a.base.rstrip("/")
class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args,**kwargs): return None
class Client:
    def __init__(self,name,location):
        self.opener=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()),NoRedirect())
        self.header=self.token=None
        self.csrf()
        email="demo-"+uuid.uuid4().hex+"@example.invalid"
        password=secrets.token_urlsafe(28)
        self.call("/api/public/register","POST",dict(email=email,password=password,name=name+" (Demo)",location=location),201)
        self.call("/login","POST",urllib.parse.urlencode(dict(username=email,password=password,**{self.param:self.token})).encode(),{200,302,303},"application/x-www-form-urlencoded")
        self.csrf()
        self.profile=self.call("/api/profile")
    def call(self,path,method="GET",data=None,expected=200,ctype="application/json"):
        if isinstance(data,dict): data=json.dumps(data).encode()
        if data is None and method!="GET": data=b""
        h={"Content-Type":ctype}
        if self.header: h[self.header]=self.token
        req=urllib.request.Request(base+path,data=data,method=method,headers=h)
        try:
            with self.opener.open(req, timeout=30) as r: code,body=r.status,r.read()
        except urllib.error.HTTPError as e: code,body=e.code,e.read()
        assert code in (expected if isinstance(expected,set) else {expected}), f"{method} {path}: {code} {body[:160]!r}"
        return json.loads(body) if body and body[:1] in (b"{",b"[") else body
    def csrf(self):
        v=self.call("/api/public/csrf")
        self.header,self.param,self.token=v["header"],v["parameter"],v["token"]
    def listing(self,item):
        title,category,condition,value,wants,description,kind=item
        boundary="hatbodol-"+uuid.uuid4().hex
        fields=dict(title=title,category=category,condition=condition,estimatedValue=str(value),preference=wants,description="DEMO SAMPLE – fictional listing. "+description)
        payload=b"".join((f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n').encode() for k,v in fields.items())
        payload+=(f'--{boundary}\r\nContent-Disposition: form-data; name="image"; filename="sample.png"\r\nContent-Type: image/png\r\n\r\n').encode()+art(kind)+f'\r\n--{boundary}--\r\n'.encode()
        product=self.call("/api/products","POST",payload,201,f"multipart/form-data; boundary={boundary}")
        print("Seeded",title,flush=True)
        return product
def art(kind):
    im=Image.new("RGB",(720,480),"#e8eeea"); d=ImageDraw.Draw(im)
    d.rounded_rectangle((28,28,692,452),28,fill="#f7f8f4")
    fc="#1a4943"; dark="#243c3a"; gold="#d5a55a"
    if kind=="keyboard":
        d.rounded_rectangle((118,145,602,335),26,fill=dark)
        for y in range(4):
            for x in range(12):
                xx=139+x*37; yy=168+y*36
                d.rounded_rectangle((xx,yy,xx+29,yy+28),4,fill="#dce7dd")
    elif kind=="headphones":
        d.arc((205,100,515,385),180,360,fill=dark,width=25)
        d.rounded_rectangle((190,230,260,350),23,fill=fc)
        d.rounded_rectangle((460,230,530,350),23,fill=fc)
    elif kind=="book":
        d.rounded_rectangle((220,91,505,390),12,fill=fc)
        d.rectangle((226,103,245,380),fill=gold)
        d.rectangle((270,155,465,169),fill="#e7e7df")
        d.rectangle((270,185,415,195),fill="#e7e7df")
        d.rectangle((270,265,455,330),fill=gold)
    elif kind=="bag":
        d.arc((280,85,440,245),180,360,fill=fc,width=13)
        d.rounded_rectangle((225,160,495,380),44,fill=fc)
        d.rounded_rectangle((250,258,470,352),23,fill=gold)
        d.line((265,293,453,293),fill=dark,width=5)
    elif kind=="lamp":
        d.polygon([(310,90),(410,90),(495,235),(225,235)],fill=gold)
        d.rectangle((350,235,370,373),fill=fc)
        d.rounded_rectangle((267,367,453,392),10,fill=fc)
    elif kind=="racket":
        d.ellipse((245,75,475,300),outline=fc,width=16)
        for pos in range(285,440,28): d.line((pos,115,pos,260),fill="#b2c9b9",width=3)
        for pos in range(115,260,28): d.line((278,pos,443,pos),fill="#b2c9b9",width=3)
        d.rounded_rectangle((345,285,374,415),9,fill=fc)
    d.text((52,422),"ILLUSTRATION / DEMO ITEM",fill="#57746c",font=ImageFont.load_default(size=17))
    out=io.BytesIO();im.save(out,"PNG");return out.getvalue()
items=[
("Mechanical keyboard","Electronics","GOOD",2800,"Wireless headphones, books","Compact keyboard; all switches working.","keyboard"),
("Wireless headphones","Electronics","LIKE_NEW",2400,"Mechanical keyboard","Illustrative over-ear Bluetooth headphones.","headphones"),
("Introduction to programming","Books & education","GOOD",650,"Fiction or stationery","Sample programming textbook with a clean cover.","book"),
("Campus backpack","Fashion & lifestyle","GOOD",1100,"Desk lamp or sports equipment","Illustrative backpack with several compartments.","bag"),
("Study desk lamp","Home & living","LIKE_NEW",900,"Backpack, study accessories","Portable adjustable study lamp.","lamp"),
("Badminton racket","Sports & hobbies","GOOD",1200,"Backpack or books","Illustrative recreational badminton racket.","racket"),
("Data structures handbook","Books & education","NEW",750,"Study accessories","Extra sample reference book.","book"),
("Spare compact keyboard","Electronics","GOOD",1800,"Lamp or backpack","Extra illustrative keyboard for sample trades.","keyboard")]
owners=[Client("Demo Campus Trader","Dhaka"),Client("Demo Book Exchange","Savar"),Client("Demo Home Exchange","Rajshahi")]
for i,item in enumerate(items): owners[i%len(owners)].listing(item)
viewer=Client("Demo QA Viewer","Dhaka")
assert len(viewer.call("/api/products"))>=len(items)
print("Demo marketplace verified: synthetic listings visible through independent account.")
