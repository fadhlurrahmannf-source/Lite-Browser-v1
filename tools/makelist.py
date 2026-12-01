# Gabung banyak blocklist jadi satu daftar domain bersih
import sys,re,urllib.request
L=["https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
"https://adguardteam.github.io/AdGuardSDNSFilter/Filters/filter.txt",
"https://big.oisd.nl/domainswild",
"https://raw.githubusercontent.com/hagezi/dns-blocklists/main/domains/pro.txt",
"https://raw.githubusercontent.com/hagezi/dns-blocklists/main/domains/popupads.txt",
"https://pgl.yoyo.org/adservers/serverlist.php?hostformat=nohtml&showintro=0&mimetype=plaintext",
"https://raw.githubusercontent.com/AdguardTeam/cname-trackers/master/data/combined_disguised_trackers_justdomains.txt"]
ALLOW={"localhost","duckduckgo.com","google.com","www.google.com","youtube.com","www.youtube.com","github.com","wikipedia.org","whatsapp.com","web.whatsapp.com"}
D=re.compile(r"^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+$")
out=set()
for u in L:
  try:
    t=urllib.request.urlopen(urllib.request.Request(u,headers={"User-Agent":"Mozilla/5.0"}),timeout=60).read().decode("utf-8","ignore")
  except Exception as e:
    print("skip",u,e);continue
  n=0
  for l in t.splitlines():
    l=l.strip().lower()
    if not l or l[0] in "#!@[":continue
    if l.startswith("||"):
      l=l[2:]
      if "^" not in l:continue
      l=l.split("^")[0]
      if "$" in l or "/" in l or "*" in l:continue
    else:
      p=l.split()
      l=p[1] if len(p)>1 and p[0] in("0.0.0.0","127.0.0.1") else p[0]
      l=l.lstrip("*.")
    if D.match(l) and l not in ALLOW:out.add(l);n+=1
  print(u,n)
open(sys.argv[1],"w").write("\n".join(sorted(out)))
print("TOTAL",len(out))
