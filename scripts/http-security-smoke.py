#!/usr/bin/env python3
"""Run against a disposable demo instance only. Creates a throwaway test account."""
import argparse, http.cookiejar, json, urllib.error, urllib.parse, urllib.request, uuid

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None

ap=argparse.ArgumentParser(description=__doc__)
ap.add_argument("--base", default="http://127.0.0.1:8080")
ap.add_argument("--disposable", action="store_true", required=True,
                help="Confirm this is a disposable test DB; the script creates an account")
ap.add_argument("--remote-demo",action="store_true",help="Allow a dedicated remote HTTPS demo deployment")
args=ap.parse_args()
u=urllib.parse.urlparse(args.base)
assert u.hostname in ("localhost", "127.0.0.1", "::1") or (args.remote_demo and u.scheme=="https"), "Remote targets require --remote-demo and HTTPS"
jar=http.cookiejar.CookieJar()
opener=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar), NoRedirect())
base=args.base.rstrip("/")
def request(path, method="GET", data=None, headers=None):
    req=urllib.request.Request(base+path, data=data, method=method, headers=headers or {})
    try:
        with opener.open(req, timeout=20) as r: return r.status, r.read()
    except urllib.error.HTTPError as e: return e.code, e.read()
def expect(status, allowed, what):
    assert status in allowed, f"{what}: expected {allowed}, got {status}"
    print(f"PASS {what}: HTTP {status}")
def payload(obj): return json.dumps(obj).encode()
def csrf():
    status, data=request("/api/public/csrf")
    expect(status,{200},"CSRF bootstrap")
    v=json.loads(data)
    return v["header"],v["parameter"],v["token"]
email="smoke-"+uuid.uuid4().hex+"@example.invalid"
pw="Throwaway-test-123456!"
reg=dict(email=email,password=pw,name="Smoke tester",location="Dhaka")
ctype={"Content-Type":"application/json"}
expect(request("/api/profile")[0],{302,303,401,403},"anonymous profile denied")
expect(request("/media/1")[0],{302,303,401,403,404},"anonymous media denied")
expect(request("/api/public/register","POST",payload(reg),ctype)[0],{403},"registration write without CSRF denied")
head,param,token=csrf()
expect(request("/api/public/register","POST",payload(reg),{**ctype,head:token})[0],{200,201,204},"register with CSRF")
form=urllib.parse.urlencode({"username":email,"password":pw,param:token}).encode()
expect(request("/login","POST",form,{"Content-Type":"application/x-www-form-urlencoded"})[0],{200,302,303},"authenticate session")
expect(request("/api/profile")[0],{200},"authenticated own profile")
expect(request("/api/admin/users")[0],{403},"ordinary user admin access denied")
profile=dict(name="Smoke tester",location="Dhaka",bio="",contact="",shareContact=False)
expect(request("/api/profile","PUT",payload(profile),ctype)[0],{403},"authenticated write without CSRF denied")
expect(request("/api/profile?v-r=uidl","PUT",payload(profile),ctype)[0],{403},"Vaadin parameter cannot bypass API CSRF")
head,param,token=csrf()
expect(request("/api/profile","PUT",payload(profile),{**ctype,head:token})[0],{200},"authenticated write with CSRF")
print("HTTP smoke passed (disposable account, no cleanup performed)")
