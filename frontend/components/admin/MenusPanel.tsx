'use client';

import { useCallback, useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Search } from 'lucide-react';
import { admin, type AdminMenu, type AdminMenuInput } from '@/lib/api/admin';
import { AdminNote, ConfirmDialog, errorMessage, Field, StatusBadge } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Badge } from '@/components/ui/shadcn/badge';
import { Card, CardContent } from '@/components/ui/shadcn/card';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from '@/components/ui/shadcn/table';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/shadcn/select';
import {
  Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle,
} from '@/components/ui/shadcn/dialog';

const EMPTY_FORM: AdminMenuInput = {
  menuName: '', path: '', component: '', visible: '0', status: '0', perms: '', icon: '', remark: '',
};

export function MenusPanel({ refreshTick, onChanged }: { refreshTick: number; onChanged: () => void }) {
  const [items, setItems] = useState<AdminMenu[]>([]);
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [createOpen, setCreateOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<AdminMenu | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<AdminMenu | null>(null);
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState<AdminMenuInput>(EMPTY_FORM);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setItems(await admin.menus());
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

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
      setDeleteTarget(null);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const openCreate = () => { setForm(EMPTY_FORM); setCreateOpen(true); };
  const openEdit = (m: AdminMenu) => {
    setForm({
      menuName: m.menuName, path: m.path || '', component: m.component || '',
      visible: m.visible, status: m.status, perms: m.perms || '', icon: m.icon || '', remark: m.remark || '',
    });
    setEditTarget(m);
  };

  const filtered = items.filter((m) => {
    const kw = keyword.trim().toLowerCase();
    if (!kw) return true;
    return [m.menuName, m.perms, m.path].some((v) => (v || '').toLowerCase().includes(kw));
  });

  return (
    <div className="space-y-4">
      <AdminNote text={error} />
      <AdminNote text={notice} kind="success" />
      <Card>
        <div className="admin-toolbar">
          <div className="relative">
            <Search size={14} className="absolute left-2.5 top-1/2 -translate-y-1/2 text-muted-foreground" />
            <Input className="w-[240px] pl-8" placeholder="搜索菜单名称、权限标识或路径" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
          </div>
          <div className="admin-toolbar-spacer" />
          <span className="text-xs text-muted-foreground">共 {items.length} 项权限</span>
          <Button size="sm" onClick={openCreate}><Plus size={14} /> 新增菜单</Button>
        </div>

        <CardContent className="p-0">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>ID</TableHead>
                  <TableHead>菜单名称</TableHead>
                  <TableHead>权限标识</TableHead>
                  <TableHead>路径 / 组件</TableHead>
                  <TableHead>可见</TableHead>
                  <TableHead>状态</TableHead>
                  <TableHead>备注</TableHead>
                  <TableHead className="text-right">操作</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {filtered.map((m) => (
                  <TableRow key={m.id}>
                    <TableCell className="admin-mono text-xs text-muted-foreground">#{m.id}</TableCell>
                    <TableCell className="font-medium">{m.menuName}</TableCell>
                    <TableCell>
                      {m.perms ? <Badge variant="secondary" className="admin-mono text-xs">{m.perms}</Badge> : '—'}
                    </TableCell>
                    <TableCell className="text-xs text-muted-foreground">
                      <div>{m.path || '—'}</div>
                      {m.component && <div className="admin-mono">{m.component}</div>}
                    </TableCell>
                    <TableCell className="text-xs">{m.visible === '0' ? '显示' : '隐藏'}</TableCell>
                    <TableCell>
                      {m.status === '0' ? <StatusBadge label="启用" tone="ok" /> : <StatusBadge label="停用" tone="muted" />}
                    </TableCell>
                    <TableCell className="text-xs text-muted-foreground max-w-[200px] truncate" title={m.remark || ''}>{m.remark || '—'}</TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button variant="ghost" size="xs" onClick={() => openEdit(m)}><Pencil size={13} /> 编辑</Button>
                        {m.perms !== 'video:list' && (
                          <Button variant="ghost" size="xs" className="text-destructive" onClick={() => setDeleteTarget(m)}>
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
          {!loading && filtered.length === 0 && (
            <div className="py-12 text-center text-sm text-muted-foreground">暂无权限菜单</div>
          )}
        </CardContent>
      </Card>

      <Dialog open={createOpen || !!editTarget} onOpenChange={(open) => { if (!open) { setCreateOpen(false); setEditTarget(null); } }}>
        <DialogContent className="sm:max-w-[560px]">
          <DialogHeader>
            <DialogTitle>{editTarget ? '编辑权限菜单' : '新增权限菜单'}</DialogTitle>
            <DialogDescription>权限标识用于后端 @PreAuthorize 校验，例如 video:list</DialogDescription>
          </DialogHeader>
          <div className="admin-form-grid py-2">
            <Field label="菜单名称 *"><Input value={form.menuName} onChange={(e) => setForm({ ...form, menuName: e.target.value })} /></Field>
            <Field label="权限标识"><Input className="admin-mono" value={form.perms || ''} onChange={(e) => setForm({ ...form, perms: e.target.value })} placeholder="如 video:audit" /></Field>
            <Field label="路由路径"><Input value={form.path || ''} onChange={(e) => setForm({ ...form, path: e.target.value })} placeholder="/admin/videos" /></Field>
            <Field label="前端组件"><Input value={form.component || ''} onChange={(e) => setForm({ ...form, component: e.target.value })} /></Field>
            <Field label="可见性">
              <Select value={form.visible} onValueChange={(v) => setForm({ ...form, visible: v })}>
                <SelectTrigger><SelectValue /></SelectTrigger>
                <SelectContent><SelectItem value="0">显示</SelectItem><SelectItem value="1">隐藏</SelectItem></SelectContent>
              </Select>
            </Field>
            <Field label="状态">
              <Select value={form.status} onValueChange={(v) => setForm({ ...form, status: v })}>
                <SelectTrigger><SelectValue /></SelectTrigger>
                <SelectContent><SelectItem value="0">启用</SelectItem><SelectItem value="1">停用</SelectItem></SelectContent>
              </Select>
            </Field>
            <Field label="图标"><Input value={form.icon || ''} onChange={(e) => setForm({ ...form, icon: e.target.value })} /></Field>
            <Field label="备注"><Input value={form.remark || ''} onChange={(e) => setForm({ ...form, remark: e.target.value })} /></Field>
          </div>
          <DialogFooter className="gap-2">
            <Button variant="outline" disabled={busy} onClick={() => { setCreateOpen(false); setEditTarget(null); }}>取消</Button>
            <Button disabled={busy} onClick={() => editTarget
              ? run(() => admin.updateMenu(editTarget.id, form), `菜单「${form.menuName}」已更新`)
              : run(() => admin.createMenu(form), `菜单「${form.menuName}」已创建`)}>保存</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => { if (!open) setDeleteTarget(null); }}
        title="删除权限菜单"
        description={`确认删除「${deleteTarget?.menuName}」吗？相关角色的该菜单授权将一并移除。`}
        busy={busy}
        onConfirm={() => deleteTarget && run(
          () => admin.deleteMenu(deleteTarget.id),
          `菜单「${deleteTarget.menuName}」已删除`)}
      />
    </div>
  );
}
