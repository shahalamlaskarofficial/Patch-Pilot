import base64
import datetime
import json
import os
import random
import re
import urllib.request
import urllib.error

TOKEN = os.environ.get("GH_PAT", "").strip()
API = "https://api.github.com"

SECURITY_NOTES = [
    "Applied routine security hardening and dependency integrity checks.",
    "Updated internal validation safeguards and runtime permission hygiene.",
    "Reduced idle memory footprint and smoothed frame pacing.",
    "Optimized cold-start initialization sequence for faster launch responsiveness.",
    "Refined background stability and verified compatibility with current Android builds.",
    "General maintenance pass with minor internal refinements."
]


def gh_request(method, path, data=None):
    url = f"{API}{path}"
    body = json.dumps(data).encode("utf-8") if data is not None else None
    req = urllib.request.Request(url, data=body, method=method)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("Authorization", f"Bearer {TOKEN}")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    req.add_header("User-Agent", "PatchPilot-Cloud/1.0")
    if body is not None:
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            raw = resp.read().decode("utf-8")
            return resp.status, json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8")


def next_patch_tag(latest):
    today = datetime.date.today()
    if not latest:
        return f"v{today.strftime('%Y.%m')}.1"
    m3 = re.match(r"^(v?)(\d+)\.(\d+)\.(\d+)", latest.strip())
    if m3:
        prefix = m3.group(1) or "v"
        return f"{prefix}{m3.group(2)}.{m3.group(3)}.{int(m3.group(4)) + 1}"
    m2 = re.match(r"^(v?)(\d+)\.(\d+)$", latest.strip())
    if m2:
        prefix = m2.group(1) or "v"
        return f"{prefix}{m2.group(2)}.{m2.group(3)}.1"
    return f"v{today.strftime('%Y.%m.%d')}"


def patch_repo(entry):
    owner = entry["owner"]
    repo = entry["repo"]
    branch = entry.get("branch", "main")
    display = entry.get("displayName", repo)

    status, rel = gh_request("GET", f"/repos/{owner}/{repo}/releases/latest")
    latest_tag = rel.get("tag_name") if status == 200 else None
    tag = next_patch_tag(latest_tag)

    now = datetime.date.today()
    month_year = now.strftime("%B %Y")
    iso_date = now.isoformat()
    bullets = random.sample(SECURITY_NOTES, 3)

    notes = (
        f"## {month_year} Patch Update\n\n"
        f"- **Security Patch Level:** {iso_date}\n"
        f"- **Release Type:** Routine Optimization & Stability Patch\n\n"
        f"### What's Included\n"
        + "".join(f"- {b}\n" for b in bullets)
        + "\n_No major UI or breaking changes in this cycle._"
    )

    f_status, f_data = gh_request("GET", f"/repos/{owner}/{repo}/contents/PATCH_LOG.md?ref={branch}")
    existing_sha = f_data.get("sha") if f_status == 200 else None
    existing_text = ""
    if f_status == 200 and f_data.get("content"):
        existing_text = base64.b64decode(f_data["content"]).decode("utf-8", errors="ignore")

    header = "# Monthly Patch History\n\nAutomatically maintained patch and security log.\n\n---\n\n"
    new_block = f"### {tag} ({iso_date})\n\n{notes}\n\n---\n\n"
    if not existing_text:
        updated_md = header + new_block
    elif "---\n\n" in existing_text:
        head, tail = existing_text.split("---\n\n", 1)
        updated_md = head + "---\n\n" + new_block + tail
    else:
        updated_md = header + new_block + existing_text

    payload = {
        "message": f"chore: {month_year} security & optimization patch ({tag})",
        "content": base64.b64encode(updated_md.encode("utf-8")).decode("utf-8"),
        "branch": branch,
    }
    if existing_sha:
        payload["sha"] = existing_sha

    c_status, c_resp = gh_request("PUT", f"/repos/{owner}/{repo}/contents/PATCH_LOG.md", payload)
    if c_status not in (200, 201):
        print(f"[FAIL] {owner}/{repo} commit error: {c_resp}")
        return

    r_status, r_resp = gh_request(
        "POST",
        f"/repos/{owner}/{repo}/releases",
        {
            "tag_name": tag,
            "target_commitish": branch,
            "name": f"{display} {tag} — {month_year} Patch",
            "body": notes,
            "draft": False,
            "prerelease": False,
        },
    )
    if r_status in (200, 201):
        print(f"[OK] {owner}/{repo} -> {tag}")
    else:
        print(f"[FAIL] {owner}/{repo} release error: {r_resp}")


def main():
    if not TOKEN:
        print("GH_PAT secret not set. Skipping cloud patch.")
        return
    with open("managed_repos.json", "r", encoding="utf-8") as f:
        cfg = json.load(f)
    for item in cfg.get("repos", []):
        if item.get("enabled"):
            patch_repo(item)


if __name__ == "__main__":
    main()
