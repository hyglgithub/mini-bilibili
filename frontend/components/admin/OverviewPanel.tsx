'use client';

import { useCallback, useEffect, useState } from 'react';
import { Users, Video, MessageSquare, Bookmark, ArrowUpRight, RefreshCw } from 'lucide-react';
import { admin, type AdminStats } from '@/lib/api/admin';
import { AdminNote, errorMessage, type AdminTab } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/shadcn/card';

export function OverviewPanel({
  onNavigate,
  refreshTick,
}: {
  onNavigate: (tab: AdminTab) => void;
  refreshTick: number;
}) {
  const [stats, setStats] = useState<AdminStats | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setStats(await admin.overview());
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load, refreshTick]);

  const cards = [
    { label: '注册用户', value: stats?.users ?? 0, tab: 'users' as AdminTab, icon: Users, tone: 'text-blue-600 bg-blue-500/12' },
    { label: '视频总数', value: stats?.videos ?? 0, tab: 'videos' as AdminTab, icon: Video, tone: 'text-violet-600 bg-violet-500/12' },
    { label: '评论总数', value: stats?.comments ?? 0, tab: 'comments' as AdminTab, icon: MessageSquare, tone: 'text-amber-600 bg-amber-500/12' },
    { label: '收藏夹总数', value: stats?.collections ?? 0, tab: 'users' as AdminTab, icon: Bookmark, tone: 'text-emerald-600 bg-emerald-500/12' },
  ];

  return (
    <div className="space-y-5">
      <AdminNote text={error} />
      <div className="flex justify-end">
        <Button variant="outline" size="sm" onClick={load} disabled={loading}>
          <RefreshCw size={14} className={loading ? 'animate-spin' : ''} />
          {loading ? '刷新中…' : '刷新数据'}
        </Button>
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {cards.map(({ label, value, tab, icon: Icon, tone }) => (
          <button key={label} type="button" onClick={() => onNavigate(tab)} className="text-left group">
            <Card className="transition-all group-hover:-translate-y-0.5 group-hover:shadow-[var(--elev-2)]">
              <CardContent className="p-5 flex items-start justify-between gap-3">
                <div>
                  <p className="text-xs font-medium text-muted-foreground">{label}</p>
                  <p className="text-3xl font-bold tracking-tight mt-2 tabular-nums">
                    {loading && !stats ? '—' : value.toLocaleString()}
                  </p>
                </div>
                <div className={`admin-stat-icon ${tone}`}>
                  <Icon size={20} />
                </div>
              </CardContent>
            </Card>
          </button>
        ))}
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="text-base">快捷管理</CardTitle>
          <CardDescription>基础权限与内容治理入口</CardDescription>
        </CardHeader>
        <CardContent className="grid grid-cols-1 md:grid-cols-3 gap-3">
          {[
            { title: '用户与角色', desc: '管理账号、角色与菜单权限分配', tab: 'users' as AdminTab },
            { title: '视频审核', desc: '待审核投稿发布、下架与限流', tab: 'videos' as AdminTab },
            { title: '评论治理', desc: '违规评论软删与恢复', tab: 'comments' as AdminTab },
          ].map((item) => (
            <button
              key={item.title}
              type="button"
              onClick={() => onNavigate(item.tab)}
              className="flex items-center justify-between rounded-xl bg-[var(--surface-2)] px-4 py-3 text-left hover:bg-[var(--surface-3)] hover:shadow-[var(--elev-1)] transition-all"
            >
              <div>
                <div className="text-sm font-semibold">{item.title}</div>
                <div className="text-xs text-muted-foreground mt-0.5">{item.desc}</div>
              </div>
              <ArrowUpRight size={16} className="text-muted-foreground" />
            </button>
          ))}
        </CardContent>
      </Card>
    </div>
  );
}
