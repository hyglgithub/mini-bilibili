'use client';

import { useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { useParams } from 'next/navigation';
import {
  bilike, getToken, getUserId, type VideoVO, type VideoCommentVO, type OperationVO, type VideoPageVO,
} from '@/lib/api/bilike';
import {
  ThumbsUp, Coins, Bookmark, Share2, Eye, Clock, Send, Trash2,
  ArrowLeft, Play, MessageSquare,
} from 'lucide-react';

function formatDuration(seconds?: number) {
  if (!seconds) return '--:--';
  return `${String(Math.floor(seconds / 60)).padStart(2, '0')}:${String(seconds % 60).padStart(2, '0')}`;
}

export default function WatchPage() {
  const params = useParams<{ id: string }>();
  const id = Number(params.id);
  const [video, setVideo] = useState<VideoVO | null>(null);
  const [operation, setOperation] = useState<OperationVO>({ isLike: false, isCoin: false, isCollect: false });
  const [comments, setComments] = useState<VideoCommentVO[]>([]);
  const [related, setRelated] = useState<VideoPageVO[]>([]);
  const [error, setError] = useState('');
  const [actionMsg, setActionMsg] = useState('');
  const [content, setContent] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setError('');
    try {
      const [v, op, c, r] = await Promise.all([
        bilike.getVideo(id),
        bilike.operation(id).catch(() => ({ isLike: false, isCoin: false, isCollect: false })),
        bilike.comments(id).catch(() => ({ records: [], total: 0 })),
        bilike.pageVideos({ pageNo: 1, pageSize: 6 }).catch(() => ({ records: [], total: 0 })),
      ]);
      setVideo(v);
      setOperation(op);
      setComments(c.records || []);
      setRelated((r.records || []).filter((x) => x.id !== id));
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }, [id]);

  useEffect(() => { load(); }, [load]);

  const runAction = async (fn: () => Promise<unknown>, ok: string) => {
    if (!getToken()) { setActionMsg('请先登录'); return; }
    setBusy(true);
    setActionMsg('');
    try {
      await fn();
      setActionMsg(ok);
      await load();
    } catch (e) {
      setActionMsg(e instanceof Error ? e.message : String(e));
    } finally {
      setBusy(false);
    }
  };

  const submitComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim()) return;
    await runAction(() => bilike.addComment(id, content.trim(), getUserId()), '评论已发布');
    setContent('');
  };

  const shareVideo = async () => {
    if (!getToken()) { setActionMsg('请先登录'); return; }
    setBusy(true);
    setActionMsg('');
    try {
      const text = await bilike.share(id);
      const link = `${window.location.origin}/watch/${id}`;
      await navigator.clipboard.writeText(link).catch(() => undefined);
      setActionMsg(`已复制分享链接：${link}${text ? ` · ${text.trim()}` : ''}`);
    } catch (e) {
      setActionMsg(e instanceof Error ? e.message : String(e));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="pt-6 space-y-6">
      <Link href="/" className="inline-flex items-center gap-1.5 text-sm text-[var(--text-color-secondary)] hover:text-[var(--accent-color)]">
        <ArrowLeft size={16} /> 返回首页
      </Link>

      {error && <div className="p-4 rounded-xl bg-red-500/10 text-sm text-red-500">加载失败：{error}</div>}
      {!video && !error && <div className="py-20 text-center text-[var(--text-color-secondary)]">加载中…</div>}

      {video && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-5">
            <section className="rounded-[var(--radius-2xl)] overflow-hidden bg-[var(--glass-bg)] border border-[var(--glass-border)] shadow-[var(--shadow-sm)]">
              <div
                className="aspect-video w-full flex items-center justify-center"
                style={video.coverImage ? { backgroundImage: `url(${video.coverImage})`, backgroundSize: 'cover' } : { background: 'linear-gradient(135deg,#1e1b4b,#0f172a)' }}
              >
                {video.videoPath ? (
                  <video controls className="w-full h-full" src={video.videoPath} poster={video.coverImage || undefined} />
                ) : (
                  <div className="text-center text-white/80 px-6">
                    <div className="w-16 h-16 mx-auto mb-3 rounded-full bg-white/10 flex items-center justify-center">
                      <Play size={26} fill="currentColor" />
                    </div>
                    <p className="text-sm">该视频暂未配置播放源</p>
                    <p className="text-xs text-white/50 mt-1">可通过投稿页或后端设置 videoPath 后播放</p>
                  </div>
                )}
              </div>
              <div className="p-5 space-y-3">
                <h1 className="text-xl font-bold text-[var(--text-color)]">{video.title}</h1>
                <div className="flex flex-wrap items-center gap-4 text-xs text-[var(--text-color-secondary)]">
                  <span><Eye size={13} className="inline mr-1" />{video.viewCount ?? 0} 播放</span>
                  <span><Clock size={13} className="inline mr-1" />{formatDuration(video.duration)}</span>
                  <span>UP 主：{video.userNickName || 'UP主'}</span>
                  <span>分区：{video.section || '未分类'}</span>
                  <span>类型：{video.type || '自制'}</span>
                </div>
                {video.tags?.length > 0 && (
                  <div className="flex flex-wrap gap-1.5">
                    {video.tags.map((t) => (
                      <span key={t} className="px-2 py-0.5 rounded-full text-[11px] bg-[color-mix(in_srgb,var(--accent-color)_12%,transparent)] text-[var(--accent-color)]">#{t}</span>
                    ))}
                  </div>
                )}
                <p className="text-sm text-[var(--text-color-secondary)] leading-relaxed">{video.description || '暂无简介'}</p>

                <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-[var(--glass-border)]">
                  <button disabled={busy} onClick={() => runAction(() => bilike.like(id), operation.isLike ? '已取消点赞' : '点赞成功')}
                    className={`flex items-center gap-1.5 px-4 py-2 rounded-full text-sm transition-all ${operation.isLike ? 'bg-[var(--accent-color)] text-white' : 'bg-[var(--bg-color)] border border-[var(--glass-border)] text-[var(--text-color)]'}`}>
                    <ThumbsUp size={16} /> {video.likes || 0}
                  </button>
                  <button disabled={busy} onClick={() => runAction(() => bilike.coin(id, 2), '投币成功')}
                    className={`flex items-center gap-1.5 px-4 py-2 rounded-full text-sm transition-all ${operation.isCoin ? 'bg-[var(--accent-color)] text-white' : 'bg-[var(--bg-color)] border border-[var(--glass-border)] text-[var(--text-color)]'}`}>
                    <Coins size={16} /> {video.coins || 0}
                  </button>
                  <button disabled={busy} onClick={() => runAction(() => bilike.collect(id, !operation.isCollect), operation.isCollect ? '已取消收藏' : '收藏成功')}
                    className={`flex items-center gap-1.5 px-4 py-2 rounded-full text-sm transition-all ${operation.isCollect ? 'bg-[var(--accent-color)] text-white' : 'bg-[var(--bg-color)] border border-[var(--glass-border)] text-[var(--text-color)]'}`}>
                    <Bookmark size={16} /> {video.collections || 0}
                  </button>
                  <button disabled={busy} onClick={shareVideo}
                    className="flex items-center gap-1.5 px-4 py-2 rounded-full text-sm bg-[var(--bg-color)] border border-[var(--glass-border)] text-[var(--text-color)]">
                    <Share2 size={16} /> {video.shares || 0}
                  </button>
                  {actionMsg && <span className="text-xs text-[var(--accent-color)]">{actionMsg}</span>}
                </div>
              </div>
            </section>

            <section className="rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] p-5 shadow-[var(--shadow-sm)]">
              <h2 className="flex items-center gap-2 text-base font-bold text-[var(--text-color)] mb-4">
                <MessageSquare size={17} className="text-[var(--accent-color)]" /> 评论 ({comments.length})
              </h2>
              <form onSubmit={submitComment} className="flex gap-2 mb-5">
                <input
                  value={content}
                  onChange={(e) => setContent(e.target.value)}
                  placeholder="发表你的看法…"
                  className="flex-1 px-4 py-2.5 rounded-xl bg-[var(--bg-color)] border border-[var(--glass-border)] text-sm text-[var(--text-color)] outline-none focus:border-[var(--accent-color)]"
                />
                <button type="submit" disabled={busy || !content.trim()}
                  className="flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-[var(--accent-color)] text-white text-sm disabled:opacity-40">
                  <Send size={15} /> 发布
                </button>
              </form>
              <div className="space-y-3">
                {comments.length === 0 ? (
                  <p className="text-sm text-[var(--text-color-secondary)] py-4 text-center">还没有评论，来抢沙发</p>
                ) : comments.map((c) => (
                  <div key={c.id} className="flex items-start gap-3 pb-3 border-b border-[var(--glass-border)] last:border-0">
                    <div className="w-8 h-8 rounded-full bg-[var(--accent-color)]/15 text-[var(--accent-color)] flex items-center justify-center text-xs font-bold shrink-0">
                      用{c.userId}
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="text-xs text-[var(--text-color-secondary)]">用户 {c.userId} · {c.createTime}</div>
                      <p className="text-sm text-[var(--text-color)] mt-1 break-words">{c.content}</p>
                      <div className="mt-1.5 flex items-center gap-3 text-[11px] text-[var(--text-color-secondary)]">
                        <span><ThumbsUp size={11} className="inline mr-1" />{c.likes || 0}</span>
                        {getUserId() === c.userId && (
                          <button onClick={() => runAction(() => bilike.deleteComment(String(c.id)), '评论已删除')}
                            className="inline-flex items-center gap-1 hover:text-red-500">
                            <Trash2 size={11} /> 删除
                          </button>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          </div>

          <aside className="space-y-3">
            <h2 className="text-base font-bold text-[var(--text-color)] px-1">相关推荐</h2>
            {related.map((v, i) => (
              <Link key={v.id} href={`/watch/${v.id}`}
                className="flex gap-3 p-2.5 rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] hover:border-[var(--accent-color)] transition-colors">
                <div className="w-28 aspect-video rounded-xl shrink-0 flex items-center justify-center text-white/90 text-xs"
                  style={v.coverImage ? { backgroundImage: `url(${v.coverImage})`, backgroundSize: 'cover' } : { background: ['#6366f1,#a855f7', '#0ea5e9,#22d3ee', '#f97316,#fb7185'][i % 3] ? `linear-gradient(135deg,${['#6366f1,#a855f7', '#0ea5e9,#22d3ee', '#f97316,#fb7185'][i % 3]})` : undefined }}>
                  <Play size={16} />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="text-sm font-medium text-[var(--text-color)] line-clamp-2">{v.title}</div>
                  <div className="text-[11px] text-[var(--text-color-secondary)] mt-1">{v.userNickName || 'UP主'} · {v.viewCount ?? 0} 播放</div>
                </div>
              </Link>
            ))}
          </aside>
        </div>
      )}
    </div>
  );
}
