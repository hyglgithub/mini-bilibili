'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { bilike, getToken, type VideoPageVO } from '@/lib/api/bilike';
import { Bookmark, Play, ArrowLeft } from 'lucide-react';

export default function FavoritesPage() {
  const [videos, setVideos] = useState<VideoPageVO[]>([]);
  const [collections, setCollections] = useState<{ id: number; name: string }[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!getToken()) { setLoading(false); return; }
    (async () => {
      try {
        const [page, cols] = await Promise.all([
          bilike.pageVideos({ pageNo: 1, pageSize: 50 }),
          bilike.collections().catch(() => []),
        ]);
        setCollections(cols);
        const flags = await Promise.all((page.records || []).map((v) =>
          bilike.operation(v.id).catch(() => ({ isLike: false, isCoin: false, isCollect: false }))));
        setVideos((page.records || []).filter((_, i) => flags[i]?.isCollect));
      } catch (e) {
        setError(e instanceof Error ? e.message : String(e));
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  return (
    <div className="pt-6 space-y-5">
      <div className="flex items-center justify-between">
        <h1 className="flex items-center gap-2 text-xl font-bold text-[var(--text-color)]">
          <Bookmark size={20} className="text-[var(--accent-color)]" /> 我的收藏
        </h1>
        <Link href="/" className="inline-flex items-center gap-1.5 text-sm text-[var(--text-color-secondary)] hover:text-[var(--accent-color)]">
          <ArrowLeft size={15} /> 返回首页
        </Link>
      </div>
      {!getToken() && <div className="p-5 rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] text-sm text-[var(--text-color-secondary)]">请先登录查看收藏</div>}
      {error && <div className="p-4 rounded-xl bg-red-500/10 text-sm text-red-500">加载失败：{error}</div>}
      {loading ? (
        <div className="text-center py-16 text-[var(--text-color-secondary)]">加载中…</div>
      ) : videos.length === 0 ? (
        <div className="p-10 text-center rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] space-y-3">
          <p className="text-[var(--text-color-secondary)]">暂无收藏的视频{collections.length > 0 ? `（已有 ${collections.length} 个收藏夹）` : ''}</p>
          <Link href="/" className="inline-block px-5 py-2 rounded-xl bg-[var(--accent-color)] text-white text-sm">去逛逛</Link>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
          {videos.map((v) => (
            <Link key={v.id} href={`/watch/${v.id}`}
              className="rounded-[var(--radius-2xl)] overflow-hidden bg-[var(--glass-bg)] border border-[var(--glass-border)] hover:border-[var(--accent-color)] transition-all">
              <div className="aspect-video bg-gradient-to-br from-indigo-500 to-purple-500 flex items-center justify-center text-white">
                <Play size={24} />
              </div>
              <div className="p-3.5">
                <h3 className="text-sm font-semibold text-[var(--text-color)]">{v.title}</h3>
                <p className="text-xs text-[var(--text-color-secondary)] mt-1">{v.viewCount ?? 0} 播放</p>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
