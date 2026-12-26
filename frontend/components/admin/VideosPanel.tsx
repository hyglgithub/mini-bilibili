'use client';

import { useCallback, useEffect, useState } from 'react';
import { Search, RotateCcw, Play, Ban, EyeOff } from 'lucide-react';
import { admin, type AdminPage, type AdminVideo } from '@/lib/api/admin';
import { AdminNote, errorMessage, Pager, StatusBadge, type Tone } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Card, CardContent } from '@/components/ui/shadcn/card';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from '@/components/ui/shadcn/table';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/shadcn/select';

const STATUS_META: Record<number, { label: string; tone: Tone }> = {
  0: { label: '待审核/下架', tone: 'warn' },
  1: { label: '已发布', tone: 'ok' },
  2: { label: '限流', tone: 'danger' },
  3: { label: '已删除', tone: 'muted' },
};

export function VideosPanel({ refreshTick, onChanged }: { refreshTick: number; onChanged: () => void }) {
  const [statusId, setStatusId] = useState('all');
  const [keyword, setKeyword] = useState('');
  const [query, setQuery] = useState({ statusId: '', keyword: '', pageNo: 1 });
  const [data, setData] = useState<AdminPage<AdminVideo> | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);

  const doQuery = (status: string, kw: string) =>
    setQuery({ statusId: status === 'all' ? '' : status, keyword: kw, pageNo: 1 });

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setData(await admin.videos({
        statusId: query.statusId ? Number(query.statusId) : undefined,
        keyword: query.keyword || undefined,
        pageNo: query.pageNo,
        pageSize: 15,
      }));
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [query]);

  useEffect(() => { load(); }, [load, refreshTick]);

  const updateStatus = async (id: number, nextStatus: number) => {
    setBusyId(id);
    setError('');
    setNotice('');
    try {
      await admin.updateVideoStatus(id, nextStatus);
      setNotice(`视频 #${id} 已更新为「${STATUS_META[nextStatus].label}」`);
      onChanged();
      await load();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-4">
      <AdminNote text={error} />
      <AdminNote text={notice} kind="success" />
      <Card>
        <div className="admin-toolbar">
          <Select value={statusId} onValueChange={setStatusId}>
            <SelectTrigger className="w-[150px]"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="all">全部状态</SelectItem>
              <SelectItem value="0">待审核/下架</SelectItem>
              <SelectItem value="1">已发布</SelectItem>
              <SelectItem value="2">限流</SelectItem>
              <SelectItem value="3">已删除</SelectItem>
            </SelectContent>
          </Select>
          <div className="relative">
            <Search size={14} className="absolute left-2.5 top-1/2 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="w-[240px] pl-8"
              placeholder="搜索视频标题"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') doQuery(statusId, keyword); }}
            />
          </div>
          <Button size="sm" onClick={() => doQuery(statusId, keyword)}><Search size={14} /> 查询</Button>
          <Button variant="outline" size="sm" onClick={() => { setStatusId('all'); setKeyword(''); doQuery('all', ''); }}>
            <RotateCcw size={14} /> 重置
          </Button>
        </div>

        <CardContent className="p-0">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>ID</TableHead>
                  <TableHead>封面</TableHead>
                  <TableHead>标题</TableHead>
                  <TableHead>UP 主</TableHead>
                  <TableHead>分区 / 类型</TableHead>
                  <TableHead className="text-right">播放</TableHead>
                  <TableHead>状态</TableHead>
                  <TableHead>创建时间</TableHead>
                  <TableHead className="text-right">操作</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {(data?.items || []).map((v) => {
                  const meta = STATUS_META[v.statusId] || { label: `状态 ${v.statusId}`, tone: 'muted' as Tone };
                  return (
                    <TableRow key={v.id}>
                      <TableCell className="admin-mono text-xs text-muted-foreground">#{v.id}</TableCell>
                      <TableCell>
                        {v.coverImage ? <img src={v.coverImage} alt="" className="admin-thumb" /> : '—'}
                      </TableCell>
                      <TableCell className="max-w-[280px] truncate font-medium" title={v.title}>{v.title}</TableCell>
                      <TableCell>{v.userNickName || '—'}</TableCell>
                      <TableCell className="text-xs text-muted-foreground whitespace-nowrap">
                        {[v.sectionName, v.typeName].filter(Boolean).join(' / ') || '—'}
                      </TableCell>
                      <TableCell className="text-right admin-mono text-xs">{v.viewCount ?? 0}</TableCell>
                      <TableCell><StatusBadge label={meta.label} tone={meta.tone} /></TableCell>
                      <TableCell className="admin-mono text-xs text-muted-foreground whitespace-nowrap">{v.createTime || '—'}</TableCell>
                      <TableCell>
                        <div className="flex items-center justify-end gap-1">
                          {v.statusId !== 1 && (
                            <Button size="xs" disabled={busyId === v.id} onClick={() => updateStatus(v.id, 1)}>
                              <Play size={12} /> 发布
                            </Button>
                          )}
                          {v.statusId === 1 && (
                            <Button variant="outline" size="xs" disabled={busyId === v.id} onClick={() => updateStatus(v.id, 0)}>
                              <EyeOff size={12} /> 下架
                            </Button>
                          )}
                          {v.statusId !== 2 && (
                            <Button variant="outline" size="xs" className="text-destructive" disabled={busyId === v.id} onClick={() => updateStatus(v.id, 2)}>
                              <Ban size={12} /> 限流
                            </Button>
                          )}
                        </div>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          </div>
          {!loading && (!data || data.items.length === 0) && (
            <div className="py-12 text-center text-sm text-muted-foreground">暂无符合条件的视频</div>
          )}
        </CardContent>
        {data && <Pager page={data.page} pageSize={data.pageSize} counts={data.counts} onChange={(pageNo) => setQuery({ ...query, pageNo })} />}
      </Card>
    </div>
  );
}
