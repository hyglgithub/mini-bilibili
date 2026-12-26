"""Admin service auth and stats verification (port 8080)."""
import json
import os
import urllib.error
import urllib.request

WEB = os.environ.get("WEB_BASE", "http://127.0.0.1:8081")
ADMIN = os.environ.get("ADMIN_BASE", "http://127.0.0.1:8080")


def req(base, method, path, token=None):
    headers = {"Authorization": "Bearer " + token} if token else {}
    r = urllib.request.Request(base + path, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=15) as resp:
            return resp.status, json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode())


_, login = req(WEB, "POST", "/api/auth/login?username=admin&password=123456")
token = (login.get("data") or {}).get("token")
assert token, f"login failed: {login}"

status, body = req(ADMIN, "GET", "/api/admin/overview", token)
assert status == 200 and set(body) == {"code", "msg", "data"} and body["code"] == 200, (status, body)
assert set(body["data"]) == {"users", "videos", "comments", "collections"}, body
print("[PASS] 管理端统计接口（video:list 权限）")

for label, headers_token in [("匿名访问", None), ("非法 token", "invalid.jwt.token")]:
    status, body = req(ADMIN, "GET", "/api/admin/overview", headers_token)
    assert body.get("code") == 401 and set(body) == {"code", "msg", "data"}, (label, status, body)
    print(f"[PASS] {label}被拒绝: code=401")


def admin_req(method, path, body=None):
    import json as _json
    data = _json.dumps(body).encode() if body is not None else None
    headers = {"Authorization": "Bearer " + token}
    if data:
        headers["Content-Type"] = "application/json"
    r = urllib.request.Request(ADMIN + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=15) as resp:
            return resp.status, _json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, _json.loads(e.read().decode())


passed = 3

for label, path in [
    ("视频审核分页", "/api/admin/videos/page?pageNo=1&pageSize=5"),
    ("视频审核筛选", "/api/admin/videos/page?statusId=1&keyword=Spring&pageNo=1&pageSize=5"),
    ("评论治理分页", "/api/admin/comments/page?pageNo=1&pageSize=5"),
    ("用户管理分页", "/api/admin/users/page?pageNo=1&pageSize=5"),
    ("字典-分区", "/api/admin/dictionaries/section"),
    ("字典-类型", "/api/admin/dictionaries/type"),
    ("字典-标签", "/api/admin/dictionaries/tag"),
]:
    status, body = admin_req("GET", path)
    assert status == 200 and set(body) == {"code", "msg", "data"} and body["code"] == 200, (label, status, body)
    passed += 1
    print(f"[PASS] {label} ({path})")

for label, headers_token in [("匿名", None), ("非法 token", "invalid.jwt.token")]:
    for path in ["/api/admin/videos/page", "/api/admin/comments/page", "/api/admin/users/page",
                 "/api/admin/roles/page", "/api/admin/menus/list", "/api/admin/dictionaries/section"]:
        status, body = req(ADMIN, "GET", path, headers_token)
        assert body.get("code") == 401, (label, path, status, body)
    passed += 1
    print(f"[PASS] {label}访问全部管理端接口被拒绝: code=401")

# 审核状态与前台首页联动（视频 #1 下架后从首页消失，恢复后重新出现）
status, body = admin_req("PUT", "/api/admin/videos/1/status", {"statusId": 0})
assert status == 200 and body["code"] == 200, (status, body)
_, web_body = req(WEB, "GET", "/api/videos/page?pageNo=1&pageSize=50", token)
assert all(v["id"] != 1 for v in web_body["data"]["records"]), "下架后视频仍出现在首页"
status, body = admin_req("PUT", "/api/admin/videos/1/status", {"statusId": 1})
assert status == 200 and body["code"] == 200, (status, body)
_, web_body = req(WEB, "GET", "/api/videos/page?pageNo=1&pageSize=50", token)
assert any(v["id"] == 1 for v in web_body["data"]["records"]), "恢复发布后视频未出现在首页"
passed += 1
print("[PASS] 视频下架/发布与首页列表联动")

# 评论软删与恢复（可逆）
status, body = admin_req("DELETE", "/api/admin/comments/1")
assert status == 200 and body["code"] == 200, (status, body)
_, page = admin_req("GET", "/api/admin/comments/page?delFlag=1&videoId=1&pageSize=50")
assert any(c["id"] == 1 for c in page["data"]["items"]), page
status, body = admin_req("PUT", "/api/admin/comments/1/restore")
assert status == 200 and body["code"] == 200, (status, body)
_, page = admin_req("GET", "/api/admin/comments/page?delFlag=0&videoId=1&pageSize=50")
assert any(c["id"] == 1 for c in page["data"]["items"]), page
passed += 1
print("[PASS] 评论软删与恢复")

# 管理员账号保护
status, body = admin_req("PUT", "/api/admin/users/1/status", {"status": "1"})
assert body.get("code") != 200 and "管理员" in (body.get("msg") or ""), (status, body)
passed += 1
print("[PASS] 管理员账号禁止停用")

# RBAC 基础管理：用户、角色、权限菜单与授权即时生效
_, role_page = admin_req("GET", "/api/admin/roles/page?pageNo=1&pageSize=100")
assert role_page["code"] == 200 and role_page["data"]["items"], role_page
_, menu_list = admin_req("GET", "/api/admin/menus/list")
assert menu_list["code"] == 200 and any(m["perms"] == "video:list" for m in menu_list["data"]), menu_list
_, user_page = admin_req("GET", "/api/admin/users/page?pageNo=1&pageSize=5")
assert "roleIds" in user_page["data"]["items"][0] and "roleNames" in user_page["data"]["items"][0], user_page
passed += 1
print("[PASS] 角色分页、菜单权限列表、用户角色信息")

# 清理可能残留的临时数据，保证幂等
_, existing_users = admin_req("GET", "/api/admin/users/page?keyword=verify_tmp_user")
for u in existing_users["data"]["items"]:
    if u["userName"] == "verify_tmp_user":
        assert admin_req("DELETE", f"/api/admin/users/{u['id']}")[1]["code"] == 200
_, existing_roles = admin_req("GET", "/api/admin/roles/page?keyword=verify_tmp_role")
for r in existing_roles["data"]["items"]:
    if r["roleKey"] == "verify_tmp_role":
        assert admin_req("DELETE", f"/api/admin/roles/{r['id']}")[1]["code"] == 200

status, created_role = admin_req("POST", "/api/admin/roles/create",
                                 {"name": "临时验证角色", "roleKey": "verify_tmp_role", "status": "0", "remark": "verify"})
assert status == 200 and created_role["code"] == 200, created_role
role_id = created_role["data"]["id"]
admin_menu_id = next(m["id"] for m in menu_list["data"] if m["perms"] == "video:list")
status, body = admin_req("PUT", f"/api/admin/roles/{role_id}/menus", {"menuIds": [admin_menu_id]})
assert status == 200 and body["code"] == 200, body
_, granted = admin_req("GET", f"/api/admin/roles/{role_id}/menus")
assert granted["data"] == [admin_menu_id], granted
passed += 1
print("[PASS] 角色新增与菜单授权")

status, created_user = admin_req("POST", "/api/admin/users/create", {
    "userName": "verify_tmp_user", "password": "TmpPass123", "nickName": "临时验证用户",
    "roleIds": [role_id],
})
assert status == 200 and created_user["code"] == 200, created_user
user_id = created_user["data"]["id"]
assert role_id in created_user["data"]["roleIds"], created_user
_, tmp_login = req(WEB, "POST", "/api/auth/login?username=verify_tmp_user&password=TmpPass123")
tmp_token = (tmp_login.get("data") or {}).get("token")
assert tmp_token, f"临时用户登录失败: {tmp_login}"
status, tmp_body = req(ADMIN, "GET", "/api/admin/roles/page", tmp_token)
assert status == 200 and tmp_body["code"] == 200, (status, tmp_body)
# 撤销授权后权限即时失效
assert admin_req("PUT", f"/api/admin/roles/{role_id}/menus", {"menuIds": []})[1]["code"] == 200
status, denied = req(ADMIN, "GET", "/api/admin/roles/page", tmp_token)
assert status == 403, (status, denied)
assert admin_req("PUT", f"/api/admin/roles/{role_id}/menus", {"menuIds": [admin_menu_id]})[1]["code"] == 200
passed += 1
print("[PASS] 用户新增/角色分配与权限即时生效、撤销")

# 编辑资料、用户角色调整
status, body = admin_req("PUT", f"/api/admin/users/{user_id}", {"nickName": "临时验证用户2", "email": "tmp@bili.local"})
assert status == 200 and body["data"]["nickName"] == "临时验证用户2", body
status, body = admin_req("PUT", f"/api/admin/users/{user_id}/roles", {"roleIds": []})
assert status == 200 and body["code"] == 200, body
_, u_page = admin_req("GET", "/api/admin/users/page?keyword=verify_tmp_user")
assert u_page["data"]["items"][0]["roleIds"] == [], u_page
passed += 1
print("[PASS] 用户资料编辑与角色分配更新")

# 保护与清理
for label, method, path in [
    ("禁止删除超级管理员角色", "DELETE", "/api/admin/roles/1"),
    ("禁止删除管理端基础菜单", "DELETE", f"/api/admin/menus/{admin_menu_id}"),
    ("禁止删除超级管理员账号", "DELETE", "/api/admin/users/1"),
]:
    status, body = admin_req(method, path)
    assert status == 200 and body["code"] != 200 and "不能" in (body.get("msg") or ""), (label, status, body)
    passed += 1
    print(f"[PASS] {label}")

assert admin_req("DELETE", f"/api/admin/users/{user_id}")[1]["code"] == 200
assert admin_req("DELETE", f"/api/admin/roles/{role_id}")[1]["code"] == 200
print("[PASS] 临时验证数据已清理")
passed += 1

print(f"\n管理端验证: {passed} 通过, 0 失败")
