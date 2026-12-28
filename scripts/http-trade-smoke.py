#!/usr/bin/env python3
"""Live two-session exchange test. Run only against a disposable demo database."""
import argparse, http.cookiejar, json, struct, urllib.error, urllib.parse, urllib.request, uuid, zlib
class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*a,**k): return None
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument("--base", default="http://127.0.0.1:8080")
parser.add_argument("--disposable", action="store_true", required=True)
parser.add_argument("--remote-demo",action="store_true",help="Allow a dedicated remote HTTPS demo deployment")
args=parser.parse_args()
u=urllib.parse.urlparse(args.base)
assert u.hostname in ("127.0.0.1","localhost","::1") or (args.remote_demo and u.scheme=="https"), "Remote targets require --remote-demo and HTTPS"
base=args.base.rstrip("/")
def check(condition, label):
    if not condition: raise AssertionError(label)
    print("PASS",label,flush=True)
def png():
    def chunk(t,b): return struct.pack(">I",len(b))+t+b+struct.pack(">I",zlib.crc32(t+b)&0xffffffff)
    return b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack(">2I5B",2,2,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(b'\x00'+b'\x22\x66\x44'*2+b'\x00'+b'\x22\x66\x44'*2))+chunk(b'IEND',b'')
class Session:
    def __init__(self,name):
        self.opener=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()),NoRedirect())
        self.email=f"{name}-{uuid.uuid4().hex}@example.invalid"
        self.password="Local-disposable-Test-123!"
        self.csrf()
        self.call("/api/public/register","POST",dict(email=self.email,password=self.password,name=name,location="Dhaka"),201)
        form=urllib.parse.urlencode(dict(username=self.email,password=self.password,**{self.param:self.token})).encode()
        self.call("/login","POST",form,{200,302,303},"application/x-www-form-urlencoded")
        self.csrf()
        self.profile=self.call("/api/profile")
    def request(self,path,method,data,ctype=None,token=True):
        h={}
        if ctype:h["Content-Type"]=ctype
        if token and hasattr(self,"token"):h[self.header]=self.token
        req=urllib.request.Request(base+path,data=data,method=method,headers=h)
        try:
            with self.opener.open(req,timeout=20) as r:return r.status,r.read()
        except urllib.error.HTTPError as e:return e.code,e.read()
    def call(self,path,method="GET",data=None,wanted=200,ctype="application/json"):
        if isinstance(data,dict):data=json.dumps(data).encode()
        if method!="GET" and data is None:data=b''
        status,body=self.request(path,method,data,ctype)
        if status not in (wanted if isinstance(wanted,set) else {wanted}):raise AssertionError(f"{method} {path}: HTTP {status}, {body[:200]!r}")
        return json.loads(body) if body and body[:1] in (b'{',b'[') else body
    def csrf(self):
        csrf=self.call("/api/public/csrf")
        self.header,self.param,self.token=csrf["header"],csrf["parameter"],csrf["token"]
    def listing(self,title):
        boundary="hatbodol-"+uuid.uuid4().hex
        fields=dict(title=title,category="Electronics",description="Working test item with good condition.",condition="GOOD",estimatedValue="100",preference="Accessories")
        payload=b''.join((f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n').encode() for k,v in fields.items())
        payload+=(f'--{boundary}\r\nContent-Disposition: form-data; name="image"; filename="item.png"\r\nContent-Type: image/png\r\n\r\n').encode()+png()+f'\r\n--{boundary}--\r\n'.encode()
        return self.call("/api/products","POST",payload,201,f"multipart/form-data; boundary={boundary}")
a,b,c=Session("A"),Session("B"),Session("C")
keyboard=a.listing("Keyboard")
headphones=b.listing("Headphones")
book=b.listing("Book")
k,h,x=keyboard["id"],headphones["id"],book["id"]
check(any(item["id"]==k for item in b.call("/api/products?query=Keyboard")),"cross-session listing and search")
check(b.call(f"/media/{k}").startswith(b'\xff\xd8'),"validated image served as JPEG")
o=b.call("/api/offers","POST",dict(targetId=k,itemIds=[h,x],message="Two items"),201)
oid=o["id"]; old=o["revisions"][-1]["id"]
check(c.request(f"/api/offers/{oid}","GET",None)[0] in (403,404),"unrelated user denied offer details")
o=a.call(f"/api/offers/{oid}/counter","POST",dict(expectedRevisionId=old,offeredIds=[k],requestedIds=[h],message="Just headphones"))
rev=o["revisions"][-1]["id"]
b.call(f"/api/offers/{oid}/decision","POST",dict(expectedRevisionId=old,decision="ACCEPT"),409)
check(True,"stale offer rejected")
b.call(f"/api/offers/{oid}/decision","POST",dict(expectedRevisionId=rev,decision="ACCEPT"))
ex=a.call("/api/exchanges")[0]; eid=ex["id"]
check(ex["status"]=="PENDING_HANDOVER" and ex["offered"][0]["ownerId"]==b.profile["id"],"counter direction and accepted exchange correct")
check(a.call("/api/products/mine")[0]["status"]=="RESERVED","accepted item reserved")
plan="Meet at public library"
a.call(f"/api/exchanges/{eid}/plan","POST",dict(expectedPlan="",plan=plan))
a.call(f"/api/exchanges/{eid}/confirm","POST",dict(expectedPlan="Wrong plan"),409)
one=a.call(f"/api/exchanges/{eid}/confirm","POST",dict(expectedPlan=plan))
check(one["status"]=="PENDING_HANDOVER","one confirmation cannot complete")
a.call(f"/api/exchanges/{eid}/reviews","POST",dict(rating=5,feedback="Too early"),409)
two=b.call(f"/api/exchanges/{eid}/confirm","POST",dict(expectedPlan=plan))
check(two["status"]=="COMPLETED","second confirmation completes")
a.call(f"/api/exchanges/{eid}/reviews","POST",dict(rating=5,feedback="Good exchange"),201)
a.call(f"/api/exchanges/{eid}/reviews","POST",dict(rating=5,feedback="Duplicate"),409)
check(True,"review integrity and duplicate protection")
check(len(b.call("/api/notifications"))>0,"notifications persisted")
print("All live exchange checks passed.")
