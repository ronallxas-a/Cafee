import json
import sys
import zipfile

path = sys.argv[1]
z = zipfile.ZipFile(path)
print("zip test:", z.testzip())
print("entries:", [i.filename for i in z.infolist()])
doc = json.loads(z.read("document.json"))
nodes = {str(k): v for k, v in doc["nodes"].items()}
pages = [nodes[str(p)] for p in doc["pages"]]
print("pages:", len(pages), "nodes:", len(nodes), "next_id:", doc["next_id"])

problems = []
seen = set()
for pid in doc["pages"]:
    stack = [pid]
    while stack:
        nid = stack.pop()
        n = nodes.get(str(nid))
        if n is None:
            problems.append(("missing node", nid))
            continue
        if str(nid) in seen:
            problems.append(("duplicate ref", nid))
        seen.add(str(nid))
        if n["type"] == "text" and n.get("width", 0) <= 0:
            problems.append(("bad width", n.get("name"), n.get("width")))
        if "transform" in n and len(n["transform"]) != 6:
            problems.append(("bad transform", n.get("name")))
        for c in n.get("children", []):
            if str(c) not in nodes:
                problems.append(("orphan child", nid, c))
            stack.append(c)

print("reachable:", len(seen), "problems:", len(problems))
for p in problems[:12]:
    print("  ", p)

# screens summary
screens = [nodes[str(c)] for p in pages for c in p.get("children", []) if nodes[str(c)]["type"] == "frame"]
print("top-level frames:", len(screens))
for s in screens:
    print(f"   {s['name'][:52]:54s} {s['width']}x{s['height']} children={len(s.get('children', []))}")
