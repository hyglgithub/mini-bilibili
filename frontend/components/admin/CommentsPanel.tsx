'use client';

import { useCallback, useEffect, useState } from 'react';
import { Search, RotateCcw, Trash2, RotateCcw as Restore } from 'lucide-react';
import { admin, type AdminComment, type AdminPage } from '@/lib/api/admin';
import { AdminNote, errorMessage, Pager, StatusBadge } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Card, CardContent } from '@/components/ui/shadcn/card';
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from '@/components/ui/shadcn/table';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/shadcn/select';

export function CommentsPanel({ refreshTick, onChanged }: { refreshTick: number; onChanged: () => void }) {
  const [delFlag, setDelFlag] = useState('all');
  const [videoId, setVideoId] = useState('');
  const [keyword, setKeyword] = useState('');
  const [query, setQuery] = useState({ delFlag: '', videoId: '', keyword: '', pageNo: 1 });
  const [data, setData] = useState<AdminPage<AdminComment> | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);

  const doQuery = () => setQuery({ delFlag: delFlag === 'all' ? '' : delFlag, videoId, keyword, pageNo: 1 });

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setData(await admin.comments({
        delFlag: query.delFlag ? Number(query.delFlag) : undefined,
        videoId: query.videoId ? Number(query.videoId) : undefined,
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

  const toggle = async (item: AdminComment) => {
    setBusyId(item.id);
    setError('');
    setNotice('');
    try {
      if (item.delFlag === 1) {
        await admin.restoreComment(item.id);
        setNotice(`评论 #${item.id} 已恢复`);
      } else {
        await admin.deleteComment(item.id);
        setNotice(`评论 #${item.id} 已删除`);
      }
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
          <Select value={delFlag} onValueChange={setDelFlag}>
            <SelectTrigger className="w-[140px]"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="all">全部状态</SelectItem>
              <SelectItem value="0">正常</SelectItem>
              <SelectItem value="1">已删除</SelectItem>
            </SelectContent>
          </Select>
          <Input className="w-[110px]" placeholder="视频 ID" value={videoId} onChange={(e) => setVideoId(e.target.value)} />
          <div className="relative">
            <Search size={14} className="absolute left-2.5 top-1/2 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="w-[220px] pl-8"
              placeholder="搜索评论内容"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') doQuery(); }}
            />
          </div>
          <Button size="sm" onClick={doQuery}><Search size={14} /> 查询</Button>
          <Button variant="outline" size="sm" onClick={() => { setDelFlag('all'); setVideoId(''); setKeyword(''); setQuery({ delFlag: '', videoId: '', keyword: '', pageNo: 1 }); }}>
            <RotateCcw size={14} /> 重置
          </Button>
        </div>

        <CardContent className="p-0">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>ID</TableHead>
                  <TableHead>所属视频</TableHead>
                  <TableHead>用户</TableHead>
                  <TableHead>内容</TableHead>
                  <TableHead className="text-right">点赞</TableHead>
                  <TableHead>状态</TableHead>
                  <TableHead>时间</TableHead>
                  <TableHead className="text-right">操作</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {(data?.items || []).map((c) => (
                  <TableRow key={c.id}>
                    <TableCell className="admin-mono text-xs text-muted-foreground">#{c.id}</TableCell>
                    <TableCell className="max-w-[180px] truncate text-xs" title={c.videoTitle}>
                      <span className="admin-mono text-muted-foreground">#{c.videoId}</span> {c.videoTitle || '—'}
                    </TableCell>
                    <TableCell>{c.userNickName || `用户 #${c.userId}`}</TableCell>
                    <TableCell className="max-w-[280px] truncate" title={c.content}>{c.content}</TableCell>
                    <TableCell className="text-right admin-mono text-xs">{c.likes ?? 0}</TableCell>
                    <TableCell>
                      {c.delFlag === 1 ? <StatusBadge label="已删除" tone="muted" /> : <StatusBadge label="正常" tone="ok" />}
                    </TableCell>
                    <TableCell className="admin-mono text-xs text-muted-foreground whitespace-nowrap">{c.createTime || '—'}</TableCell>
                    <TableCell className="text-right">
                      {c.delFlag === 1 ? (
                        <Button variant="outline" size="xs" disabled={busyId === c.id} onClick={() => toggle(c)}>
                          <Restore size={12} /> 恢复
                        </Button>
                      ) : (
                        <Button variant="outline" size="xs" className="text-destructive" disabled={busyId === c.id} onClick={() => toggle(c)}>
                          <Trash2 size={12} /> 删除
                        </Button>
                      )}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>
          {!loading && (!data || data.items.length === 0) && (
            <div className="py-12 text-center text-sm text-muted-foreground">暂无符合条件的评论</div>
          )}
        </CardContent>
        {data && <Pager page={data.page} pageSize={data.pageSize} counts={data.counts} onChange={(pageNo) => setQuery({ ...query, pageNo })} />}
      </Card>
    </div>
  );
}
