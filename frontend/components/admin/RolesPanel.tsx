'use client';

import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, RotateCcw, Pencil, Trash2, ShieldCheck, CheckSquare } from 'lucide-react';
import { admin, type AdminMenu, type AdminPage, type AdminRole, type AdminRoleInput } from '@/lib/api/admin';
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

const EMPTY_FORM: AdminRoleInput = { name: '', roleKey: '', status: '0', remark: '' };

export function RolesPanel({ refreshTick, onChanged }: { refreshTick: number; onChanged: () => void }) {
  const [keyword, setKeyword] = useState('');
  const [query, setQuery] = useState({ keyword: '', pageNo: 1 });
  const [data, setData] = useState<AdminPage<AdminRole> | null>(null);
  const [menus, setMenus] = useState<AdminMenu[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [createOpen, setCreateOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<AdminRole | null>(null);
  const [permTarget, setPermTarget] = useState<AdminRole | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<AdminRole | null>(null);
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState<AdminRoleInput>(EMPTY_FORM);
  const [selectedMenus, setSelectedMenus] = useState<number[]>([]);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [page, menuList] = await Promise.all([
        admin.roles({ keyword: query.keyword || undefined, pageNo: query.pageNo, pageSize: 15 }),
        admin.menus(),
      ]);
      setData(page);
      setMenus(menuList);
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
      setPermTarget(null);
      setDeleteTarget(null);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const openCreate = () => { setForm(EMPTY_FORM); setCreateOpen(true); };
  const openEdit = (role: AdminRole) => {
    setForm({ name: role.name, roleKey: role.roleKey, status: role.status, remark: role.remark || '' });
    setEditTarget(role);
  };
  const openPerms = async (role: AdminRole) => {
    setError('');
    try {
      setSelectedMenus(await admin.roleMenus(role.id));
      setPermTarget(role);
    } catch (err) {
      setError(errorMessage(err));
    }
  };
  const toggleMenu = (id: number) => {
    setSelectedMenus((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  };

  return (
    <div className="space-y-4">
      <AdminNote text={error} />
      <AdminNote text={notice} kind="success" />
      <Card>
        <div className="admin-toolbar">
          <div className="relative">
            <Search size={14} className="absolute left-2.5 top-1/2 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="w-[220px] pl-8"
              placeholder="搜索角色名称或标识"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') setQuery({ keyword, pageNo: 1 }); }}
            />
          </div>
          <Button size="sm" onClick={() => setQuery({ keyword, pageNo: 1 })}><Search size={14} /> 查询</Button>
          <Button variant="outline" size="sm" onClick={() => { setKeyword(''); setQuery({ keyword: '', pageNo: 1 }); }}>
            <RotateCcw size={14} /> 重置
          </Button>
          <div className="admin-toolbar-spacer" />
          <Button size="sm" onClick={openCreate}><Plus size={14} /> 新增角色</Button>
        </div>

        <CardContent className="p-0">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>ID</TableHead>
                  <TableHead>角色名称</TableHead>
                  <TableHead>角色标识</TableHead>
                  <TableHead>授权菜单</TableHead>
                  <TableHead>状态</TableHead>
                  <TableHead>备注</TableHead>
                  <TableHead>创建时间</TableHead>
                  <TableHead className="text-right">操作</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {(data?.items || []).map((r) => (
                  <TableRow key={r.id}>
                    <TableCell className="admin-mono text-xs text-muted-foreground">#{r.id}</TableCell>
                    <TableCell className="font-medium">{r.name}</TableCell>
                    <TableCell><Badge variant="outline" className="admin-mono text-xs">{r.roleKey}</Badge></TableCell>
                    <TableCell>
                      <button type="button" onClick={() => openPerms(r)} className="text-xs text-primary hover:underline">
                        {r.menuCount ?? 0} 项权限
                      </button>
                    </TableCell>
                    <TableCell>
                      {r.status === '0' ? <StatusBadge label="启用" tone="ok" /> : <StatusBadge label="停用" tone="muted" />}
                    </TableCell>
                    <TableCell className="text-xs text-muted-foreground max-w-[220px] truncate" title={r.remark || ''}>{r.remark || '—'}</TableCell>
                    <TableCell className="admin-mono text-xs text-muted-foreground whitespace-nowrap">{r.createTime || '—'}</TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button variant="ghost" size="xs" onClick={() => openPerms(r)}>
                          <ShieldCheck size={13} /> 权限
                        </Button>
                        <Button variant="ghost" size="xs" onClick={() => openEdit(r)}>
                          <Pencil size={13} /> 编辑
                        </Button>
                        {r.roleKey !== 'admin' && (
                          <Button variant="ghost" size="xs" className="text-destructive" onClick={() => setDeleteTarget(r)}>
                            <Trash2 size={13} /> 删除
                          </Button>
                        )}
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>
          {!loading && (!data || data.items.length === 0) && (
            <div className="py-12 text-center text-sm text-muted-foreground">暂无符合条件的角色</div>
          )}
        </CardContent>
        {data && <Pager page={data.page} pageSize={data.pageSize} counts={data.counts} onChange={(pageNo) => setQuery({ ...query, pageNo })} />}
      </Card>

      {/* 新增 / 编辑角色 */}
      <Dialog open={createOpen || !!editTarget} onOpenChange={(open) => { if (!open) { setCreateOpen(false); setEditTarget(null); } }}>
        <DialogContent className="sm:max-w-[480px]">
          <DialogHeader>
            <DialogTitle>{editTarget ? '编辑角色' : '新增角色'}</DialogTitle>
            <DialogDescription>角色标识用于权限模型，创建后可在「权限」中分配菜单</DialogDescription>
          </DialogHeader>
          <div className="space-y-3 py-2">
            <Field label="角色名称 *"><Input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="如 内容审核员" /></Field>
            <Field label="角色标识 *" hint="以字母开头，仅含字母、数字、下划线或连字符">
              <Input value={form.roleKey} onChange={(e) => setForm({ ...form, roleKey: e.target.value })} placeholder="如 reviewer" />
            </Field>
            <div className="admin-form-grid">
              <Field label="状态">
                <Select value={form.status} onValueChange={(v) => setForm({ ...form, status: v })}>
                  <SelectTrigger><SelectValue /></SelectTrigger>
                  <SelectContent>
                    <SelectItem value="0">启用</SelectItem>
                    <SelectItem value="1">停用</SelectItem>
                  </SelectContent>
                </Select>
              </Field>
              <Field label="备注"><Input value={form.remark || ''} onChange={(e) => setForm({ ...form, remark: e.target.value })} /></Field>
            </div>
          </div>
          <DialogFooter className="gap-2">
            <Button variant="outline" disabled={busy} onClick={() => { setCreateOpen(false); setEditTarget(null); }}>取消</Button>
            <Button disabled={busy} onClick={() => editTarget
              ? run(() => admin.updateRole(editTarget.id, form), `角色 ${form.name} 已更新`)
              : run(() => admin.createRole(form), `角色 ${form.name} 已创建`)}>
              保存
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* 分配菜单权限 */}
      <Dialog open={!!permTarget} onOpenChange={(open) => { if (!open) setPermTarget(null); }}>
        <DialogContent className="sm:max-w-[560px]">
          <DialogHeader>
            <DialogTitle>分配菜单权限 · {permTarget?.name}</DialogTitle>
            <DialogDescription>勾选后该角色下所有用户即时获得对应权限</DialogDescription>
          </DialogHeader>
          <div className="flex items-center justify-between gap-2 mb-2">
            <span className="text-xs text-muted-foreground">已选 {selectedMenus.length} / {menus.length} 项</span>
            <div className="flex gap-2">
              <Button variant="outline" size="xs" onClick={() => setSelectedMenus(menus.map((m) => m.id))}>
                <CheckSquare size={12} /> 全选
              </Button>
              <Button variant="outline" size="xs" onClick={() => setSelectedMenus([])}>清空</Button>
            </div>
          </div>
          <div className="admin-checkbox-list">
            {menus.map((m) => (
              <label key={m.id} className="admin-checkbox-row">
                <Checkbox checked={selectedMenus.includes(m.id)} onCheckedChange={() => toggleMenu(m.id)} />
                <span className="flex-1 font-medium">{m.menuName}</span>
                <Badge variant="outline" className="admin-mono text-[11px]">{m.perms || m.path || '—'}</Badge>
              </label>
            ))}
          </div>
          <DialogFooter className="gap-2 mt-4">
            <Button variant="outline" disabled={busy} onClick={() => setPermTarget(null)}>取消</Button>
            <Button disabled={busy} onClick={() => permTarget && run(
              () => admin.assignRoleMenus(permTarget.id, selectedMenus),
              `角色 ${permTarget.name} 权限已更新`)}>
              <ShieldCheck size={14} /> 保存授权
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => { if (!open) setDeleteTarget(null); }}
        title="删除角色"
        description={`确认删除角色「${deleteTarget?.name}」吗？相关用户与菜单授权将一并移除。`}
        busy={busy}
        onConfirm={() => deleteTarget && run(
          () => admin.deleteRole(deleteTarget.id),
          `角色 ${deleteTarget.name} 已删除`)}
      />
    </div>
  );
}
