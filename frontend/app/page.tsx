'use client';

import { Suspense, useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter, useSearchParams } from 'next/navigation';
import { bilike, type VideoPageVO, type VideoVO } from '@/lib/api/bilike';
import { Play, Eye, Clock, Sparkles, Flame, LayoutGrid, ChevronLeft, ChevronRight } from 'lucide-react';

type Tab = 'all' | 'recommend' | 'hot';

function formatDuration(seconds?: number) {
  if (!seconds) return '--:--';
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

const COVERS = [
  'linear-gradient(135deg,#6366f1,#a855f7)',
  'linear-gradient(135deg,#0ea5e9,#22d3ee)',
  'linear-gradient(135deg,#f97316,#fb7185)',
  'linear-gradient(135deg,#10b981,#14b8a6)',
  'linear-gradient(135deg,#8b5cf6,#ec4899)',
  'linear-gradient(135deg,#f59e0b,#ef4444)',
];

function VideoTile({ video, index }: { video: VideoPageVO | VideoVO; index: number }) {
  const cover = 'coverImage' in video ? video.coverImage : '';
  return (
    <Link
      href={`/watch/${video.id}`}
      className="group rounded-[var(--radius-2xl)] overflow-hidden bg-[var(--glass-bg)] border border-[var(--glass-border)] shadow-[var(--shadow-sm)] hover:shadow-[0_12px_32px_var(--shadow-color)] hover:-translate-y-1 transition-all duration-200"
    >
      <div
        className="relative aspect-video w-full overflow-hidden"
        style={cover ? { backgroundImage: `url(${cover})`, backgroundSize: 'cover', backgroundPosition: 'center' } : { background: COVERS[index % COVERS.length] }}
      >
        <div className="absolute inset-0 bg-black/5 group-hover:bg-black/15 transition-colors" />
        <div className="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
          <div className="w-12 h-12 rounded-full bg-white/90 text-[var(--accent-color)] flex items-center justify-center shadow-lg">
            <Play size={20} fill="currentColor" />
          </div>
        </div>
        <span className="absolute bottom-2 right-2 px-1.5 py-0.5 rounded bg-black/65 text-white text-[11px] flex items-center gap-1">
          <Clock size={11} /> {formatDuration(video.duration)}
        </span>
      </div>
      <div className="p-3.5">
        <h3 className="font-semibold text-sm text-[var(--text-color)] line-clamp-2 min-h-[2.5rem] group-hover:text-[var(--accent-color)] transition-colors">
          {video.title}
        </h3>
        <div className="mt-2 flex items-center justify-between text-xs text-[var(--text-color-secondary)]">
          <span className="truncate max-w-[60%]">{'userNickName' in video && video.userNickName ? video.userNickName : 'UP主'}</span>
          <span className="flex items-center gap-1 shrink-0"><Eye size={12} /> {video.viewCount ?? 0}</span>
        </div>
      </div>
    </Link>
  );
}

function HomePage() {
  const params = useSearchParams();
  const router = useRouter();
  const q = params.get('q') || '';
  const [tab, setTab] = useState<Tab>('all');
  const [query, setQuery] = useState(q);
  const [pageNo, setPageNo] = useState(1);
  const [videos, setVideos] = useState<(VideoPageVO | VideoVO)[]>([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  useEffect(() => { setQuery(q); }, [q]);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    setNotice('');
    try {
      if (tab === 'recommend') {
        const ids = await bilike.recommendations(1);
        if (ids.length > 0) {
          const batch = await bilike.getVideosBatch(ids.filter((x) => /^\d+$/.test(x)).join(','));
          setVideos(batch);
          setTotal(batch.length);
          return;
        }
        setNotice('暂无个性化行为数据，已为你展示全部视频；观看/点赞后推荐会更精准');
      }
      const data = await bilike.pageVideos({ pageNo, pageSize: 12, title: tab === 'all' ? query || undefined : undefined });
      let list: VideoPageVO[] = data.records || [];
      if (tab === 'hot') {
        list = [...list].sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0));
      }
      setVideos(list);
      setTotal(data.total || list.length);
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    } finally {
      setLoading(false);
    }
  }, [tab, pageNo, query]);

  useEffect(() => { load(); }, [load]);

  const switchTab = (next: Tab) => {
    setTab(next);
    setPageNo(1);
    if (q) router.replace('/', { scroll: false });
  };

  return (
    <div className="pt-6 space-y-6">
      <section className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2">
          {([
            { id: 'all', label: '全部视频', icon: LayoutGrid },
            { id: 'recommend', label: '个性化推荐', icon: Sparkles },
            { id: 'hot', label: '热门排行', icon: Flame },
          ] as const).map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              onClick={() => switchTab(id)}
              className={`flex items-center gap-1.5 px-4 py-2 rounded-[var(--radius-full)] text-sm font-medium transition-all ${
                tab === id
                  ? 'bg-[var(--accent-color)] text-white shadow-md'
                  : 'bg-[var(--glass-bg)] border border-[var(--glass-border)] text-[var(--text-color)] hover:opacity-85'
              }`}
            >
              <Icon size={15} /> {label}
            </button>
          ))}
        </div>
        <span className="text-xs text-[var(--text-color-secondary)]">共 {total} 个视频</span>
      </section>

      {notice && <div className="px-4 py-2.5 rounded-xl bg-[color-mix(in_srgb,var(--accent-color)_10%,transparent)] text-xs text-[var(--text-color)]">{notice}</div>}
      {error && <div className="px-4 py-3 rounded-xl bg-red-500/10 border border-red-500/30 text-sm text-red-500">加载失败：{error}</div>}

      {loading ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] overflow-hidden animate-pulse">
              <div className="aspect-video bg-[var(--bg-color)]" />
              <div className="p-4 space-y-2"><div className="h-4 bg-[var(--bg-color)] rounded" /><div className="h-3 w-2/3 bg-[var(--bg-color)] rounded" /></div>
            </div>
          ))}
        </div>
      ) : videos.length === 0 ? (
        <div className="text-center py-20 text-[var(--text-color-secondary)]">暂无视频数据</div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {videos.map((v, i) => <VideoTile key={v.id} video={v} index={i} />)}
        </div>
      )}

      {tab === 'all' && total > 12 && (
        <div className="flex items-center justify-center gap-4 pt-2">
          <button disabled={pageNo <= 1} onClick={() => setPageNo((n) => n - 1)}
            className="flex items-center gap-1 px-4 py-2 rounded-xl border border-[var(--glass-border)] text-sm text-[var(--text-color)] disabled:opacity-40">
            <ChevronLeft size={16} /> 上一页
          </button>
          <span className="text-sm text-[var(--text-color-secondary)]">第 {pageNo} / {Math.ceil(total / 12)} 页</span>
          <button disabled={pageNo >= Math.ceil(total / 12)} onClick={() => setPageNo((n) => n + 1)}
            className="flex items-center gap-1 px-4 py-2 rounded-xl border border-[var(--glass-border)] text-sm text-[var(--text-color)] disabled:opacity-40">
            下一页 <ChevronRight size={16} />
          </button>
        </div>
      )}
    </div>
  );
}

export default function Home() {
  return (
    <Suspense fallback={<div className="py-20 text-center text-[var(--text-color-secondary)]">加载中…</div>}>
      <HomePage />
    </Suspense>
  );
}
