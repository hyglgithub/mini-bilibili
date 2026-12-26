'use client';

import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, RotateCcw, Pencil, KeyRound, Trash2, Ban, CheckCircle2, UserCog } from 'lucide-react';
import { admin, type AdminPage, type AdminRole, type AdminUser } from '@/lib/api/admin';
import { AdminNote, ConfirmDialog, errorMessage, Field, Pager, StatusBadge } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Badge } from '@/components/ui/shadcn/badge';
import { Card, CardContent } from '@/components/ui/shadcn/card';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/shadcn/select';
import {
  Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle,
} from '@/components/ui/shadcn/dialog';
import { Checkbox } from '@/components/ui/shadcn/checkbox';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from '@/components/ui/shadcn/table';

export function UsersPanel({ refreshTick, onChanged }: { refreshTick: number; onChanged: () => void }) {
  const [status, setStatus] = useState('all');
  const [keyword, setKeyword] = useState('');
  const [query, setQuery] = useState({ status: '', keyword: '', pageNo: 1 });
  const [data, setData] = useState<AdminPage<AdminUser> | null>(null);
  const [roles, setRoles] = useState<AdminRole[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [createOpen, setCreateOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<AdminUser | null>(null);
  const [roleTarget, setRoleTarget] = useState<AdminUser | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<AdminUser | null>(null);
  const [busy, setBusy] = useState(false);

  const [form, setForm] = useState({ userName: '', password: '', nickName: '', email: '', phoneNumber: '' });
  const [editForm, setEditForm] = useState({ nickName: '', email: '', phoneNumber: '' });
  const [selectedRoles, setSelectedRoles] = useState<number[]>([]);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [page, rolePage] = await Promise.all([
        admin.users({
          status: query.status || undefined,
          keyword: query.keyword || undefined,
          pageNo: query.pageNo,
          pageSize: 15,
        }),
        admin.roles({ pageNo: 1, pageSize: 100 }),
      ]);
      setData(page);
      setRoles(rolePage.items);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [query]);

  useEffect(() => { load(); }, [load, refreshTick]);

  const run = async (fn: () => Promise<unknown>, success: string) => {
    setBusy(true);
    setError('');
    setNotice('');
    try {
      await fn();
      setNotice(success);
      onChanged();
      await load();
      setCreateOpen(false);
      setEditTarget(null);
      setRoleTarget(null);
      setDeleteTarget(null);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const toggleRole = (id: number) => {
    setSelectedRoles((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  };

  const openCreate = () => {
    setForm({ userName: '', password: '', nickName: '', email: '', phoneNumber: '' });
    setSelectedRoles([]);
    setCreateOpen(true);
  };

  const openEdit = (user: AdminUser) => {
    setEditForm({ nickName: user.nickName || '', email: user.email || '', phoneNumber: user.phoneNumber || '' });
    setEditTarget(user);
  };

  const openRoles = (user: AdminUser) => {
    setSelectedRoles(user.roleIds || []);
    setRoleTarget(user);
  };

  return (
    <div className="space-y-4">
      <AdminNote text={error} />
      <AdminNote text={notice} kind="success" />
      <Card>
        <div className="admin-toolbar">
          <Select value={status} onValueChange={setStatus}>
            <SelectTrigger className="w-[140px]"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="all">全部状态</SelectItem>
              <SelectItem value="0">正常</SelectItem>
              <SelectItem value="1">已停用</SelectItem>
            </SelectContent>
          </Select>
          <div className="relative">
            <Search size={14} className="absolute left-2.5 top-1/2 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="w-[220px] pl-8"
              placeholder="搜索用户名或昵称"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') setQuery({ status: status === 'all' ? '' : status, keyword, pageNo: 1 }); }}
            />
          </div>
          <Button size="sm" onClick={() => setQuery({ status: status === 'all' ? '' : status, keyword, pageNo: 1 })}>
            <Search size={14} /> 查询
          </Button>
          <Button variant="outline" size="sm" onClick={() => { setStatus('all'); setKeyword(''); setQuery({ status: '', keyword: '', pageNo: 1 }); }}>
            <RotateCcw size={14} /> 重置
          </Button>
          <div className="admin-toolbar-spacer" />
          <Button size="sm" onClick={openCreate}><Plus size={14} /> 新增用户</Button>
        </div>

        <CardContent className="p-0">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>ID</TableHead>
                  <TableHead>用户名</TableHead>
                  <TableHead>昵称</TableHead>
                  <TableHead>角色</TableHead>
                  <TableHead>状态</TableHead>
                  <TableHead>联系方式</TableHead>
                  <TableHead>注册时间</TableHead>
                  <TableHead className="text-right">操作</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {(data?.items || []).map((u) => (
                  <TableRow key={u.id}>
                    <TableCell className="admin-mono text-xs text-muted-foreground">#{u.id}</TableCell>
                    <TableCell className="font-medium">{u.userName}</TableCell>
                    <TableCell>{u.nickName || '—'}</TableCell>
                    <TableCell>
                      <div className="flex flex-wrap gap-1">
                        {(u.roleNames || []).length > 0 ? u.roleNames.map((name, idx) => (
                          <Badge key={`${name}-${idx}`} variant="outline" className="text-[11px]">{name}</Badge>
                        )) : <span className="text-xs text-muted-foreground">未分配</span>}
                      </div>
                    </TableCell>
                    <TableCell>
                      {u.status === '0'
                        ? <StatusBadge label="正常" tone="ok" />
                        : <StatusBadge label="已停用" tone="danger" />}
                    </TableCell>
                    <TableCell className="text-xs text-muted-foreground">
                      <div>{u.email || '—'}</div>
                      {u.phoneNumber && <div>{u.phoneNumber}</div>}
                    </TableCell>
                    <TableCell className="admin-mono text-xs text-muted-foreground whitespace-nowrap">{u.createTime || '—'}</TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button variant="ghost" size="xs" onClick={() => openEdit(u)} title="编辑资料">
                          <Pencil size={13} /> 编辑
                        </Button>
                        <Button variant="ghost" size="xs" onClick={() => openRoles(u)} title="分配角色">
                          <UserCog size={13} /> 角色
                        </Button>
                        {u.id !== 1 && (
                          <>
                            <Button
                              variant="ghost"
                              size="xs"
                              onClick={() => run(() => admin.updateUserStatus(u.id, u.status === '0' ? '1' : '0'),
                                `用户 ${u.userName} 已${u.status === '0' ? '停用' : '启用'}`)}
                            >
                              {u.status === '0' ? <Ban size={13} /> : <CheckCircle2 size={13} />}
                              {u.status === '0' ? '停用' : '启用'}
                            </Button>
                            <Button variant="ghost" size="xs" className="text-destructive" onClick={() => setDeleteTarget(u)}>
                              <Trash2 size={13} /> 删除
                            </Button>
                          </>
                        )}
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>
          {!loading && (!data || data.items.length === 0) && (
            <div className="py-12 text-center text-sm text-muted-foreground">暂无符合条件的用户</div>
          )}
        </CardContent>
        {data && <Pager page={data.page} pageSize={data.pageSize} counts={data.counts} onChange={(pageNo) => setQuery({ ...query, pageNo })} />}
      </Card>

      {/* 新增用户 */}
      <Dialog open={createOpen} onOpenChange={setCreateOpen}>
        <DialogContent className="sm:max-w-[540px]">
          <DialogHeader>
            <DialogTitle>新增用户</DialogTitle>
            <DialogDescription>创建账号并分配角色，密码使用 BCrypt 加密存储</DialogDescription>
          </DialogHeader>
          <div className="admin-form-grid py-2">
            <Field label="登录用户名 *">
              <Input value={form.userName} onChange={(e) => setForm({ ...form, userName: e.target.value })} placeholder="如 editor01" />
            </Field>
            <Field label="初始密码 *">
              <Input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="至少 6 位" />
            </Field>
            <Field label="昵称">
              <Input value={form.nickName} onChange={(e) => setForm({ ...form, nickName: e.target.value })} />
            </Field>
            <Field label="邮箱">
              <Input value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </Field>
            <Field label="手机号">
              <Input value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} />
            </Field>
          </div>
          <div className="space-y-2">
            <p className="text-xs font-medium">分配角色</p>
            <div className="admin-checkbox-list">
              {roles.map((r) => (
                <label key={r.id} className="admin-checkbox-row">
                  <Checkbox checked={selectedRoles.includes(r.id)} onCheckedChange={() => toggleRole(r.id)} />
                  <span className="flex-1">{r.name}</span>
                  <span className="admin-mono text-xs text-muted-foreground">{r.roleKey}</span>
                </label>
              ))}
            </div>
          </div>
          <DialogFooter className="gap-2">
            <Button variant="outline" onClick={() => setCreateOpen(false)} disabled={busy}>取消</Button>
            <Button disabled={busy} onClick={() => run(
              () => admin.createUser({ ...form, roleIds: selectedRoles }),
              `用户 ${form.userName} 已创建`)}>
              <Plus size={14} /> 创建
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* 编辑资料 */}
      <Dialog open={!!editTarget} onOpenChange={(open) => { if (!open) setEditTarget(null); }}>
        <DialogContent className="sm:max-w-[480px]">
          <DialogHeader>
            <DialogTitle>编辑用户资料</DialogTitle>
            <DialogDescription>{editTarget?.userName} · #{editTarget?.id}</DialogDescription>
          </DialogHeader>
          <div className="space-y-3 py-2">
            <Field label="昵称"><Input value={editForm.nickName} onChange={(e) => setEditForm({ ...editForm, nickName: e.target.value })} /></Field>
            <Field label="邮箱"><Input value={editForm.email} onChange={(e) => setEditForm({ ...editForm, email: e.target.value })} /></Field>
            <Field label="手机号"><Input value={editForm.phoneNumber} onChange={(e) => setEditForm({ ...editForm, phoneNumber: e.target.value })} /></Field>
          </div>
          <DialogFooter className="gap-2">
            <Button variant="outline" onClick={() => setEditTarget(null)} disabled={busy}>取消</Button>
            <Button disabled={busy} onClick={() => editTarget && run(
              () => admin.updateUser(editTarget.id, editForm),
              `用户 ${editTarget.userName} 资料已更新`)}>保存</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* 分配角色 */}
      <Dialog open={!!roleTarget} onOpenChange={(open) => { if (!open) setRoleTarget(null); }}>
        <DialogContent className="sm:max-w-[440px]">
          <DialogHeader>
            <DialogTitle>分配角色</DialogTitle>
            <DialogDescription>为 {roleTarget?.userName} 选择一个或多个角色，权限即时生效</DialogDescription>
          </DialogHeader>
          <div className="admin-checkbox-list my-2">
            {roles.map((r) => (
              <label key={r.id} className="admin-checkbox-row">
                <Checkbox checked={selectedRoles.includes(r.id)} onCheckedChange={() => toggleRole(r.id)} />
                <span className="flex-1 font-medium">{r.name}</span>
                <span className="admin-mono text-xs text-muted-foreground">{r.roleKey}</span>
              </label>
            ))}
          </div>
          <DialogFooter className="gap-2">
            <Button variant="outline" onClick={() => setRoleTarget(null)} disabled={busy}>取消</Button>
            <Button disabled={busy} onClick={() => roleTarget && run(
              () => admin.assignUserRoles(roleTarget.id, selectedRoles),
              `用户 ${roleTarget.userName} 角色已更新`)}>
              <KeyRound size={14} /> 保存授权
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => { if (!open) setDeleteTarget(null); }}
        title="删除用户"
        description={`确认删除用户 ${deleteTarget?.userName} 吗？该账号将被停用并移除角色关联。`}
        busy={busy}
        onConfirm={() => deleteTarget && run(
          () => admin.deleteUser(deleteTarget.id),
          `用户 ${deleteTarget.userName} 已删除`)}
      />
    </div>
  );
}
