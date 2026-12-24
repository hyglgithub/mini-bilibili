'use client';

import { useState } from 'react';
import { ThumbsUp, Trash2, MessageCircle, Send } from 'lucide-react';
import type { VideoCommentVO } from '@/lib/api/bilike';

interface Props {
  comment: VideoCommentVO;
  depth: number;
  currentUserId: number;
  busy: boolean;
  onSubmitReply: (parent: VideoCommentVO, content: string) => Promise<void>;
  onDelete: (comment: VideoCommentVO) => Promise<void>;
  onLike: (comment: VideoCommentVO) => Promise<void>;
}

export function CommentItem({
  comment, depth, currentUserId, busy, onSubmitReply, onDelete, onLike,
}: Props) {
  const [replying, setReplying] = useState(false);
  const [text, setText] = useState('');
  const children = comment.children || [];

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!text.trim()) return;
    await onSubmitReply(comment, text.trim());
    setText('');
    setReplying(false);
  };

  return (
    <div className={depth > 0 ? (depth <= 4 ? 'pl-4 border-l-2 border-[var(--glass-border)]' : 'pl-2') : ''}>
      <div className="flex items-start gap-3 pb-3 border-b border-[var(--glass-border)] last:border-0">
        <div className="w-8 h-8 rounded-full bg-[var(--accent-color)]/15 text-[var(--accent-color)] flex items-center justify-center text-xs font-bold shrink-0">
          用{comment.userId}
        </div>
        <div className="flex-1 min-w-0">
          <div className="text-xs text-[var(--text-color-secondary)]">
            用户 {comment.userId} · {comment.createTime}
            {comment.replyUserName && <span className="ml-1.5">回复 @{comment.replyUserName}</span>}
          </div>
          <p className="text-sm text-[var(--text-color)] mt-1 break-words">{comment.content}</p>
          <div className="mt-1.5 flex items-center gap-3 text-[11px] text-[var(--text-color-secondary)]">
            <button disabled={busy} onClick={() => onLike(comment)}
              className="inline-flex items-center gap-1 hover:text-[var(--accent-color)]">
              <ThumbsUp size={11} /> {comment.likes || 0}
            </button>
            <button onClick={() => setReplying((v) => !v)}
              className="inline-flex items-center gap-1 hover:text-[var(--accent-color)]">
              <MessageCircle size={11} /> 回复
            </button>
            {currentUserId === comment.userId && (
              <button disabled={busy} onClick={() => onDelete(comment)}
                className="inline-flex items-center gap-1 hover:text-red-500">
                <Trash2 size={11} /> 删除
              </button>
            )}
          </div>
          {replying && (
            <form onSubmit={submit} className="mt-2 flex gap-2">
              <input
                autoFocus
                value={text}
                onChange={(e) => setText(e.target.value)}
                placeholder={`回复 用户${comment.userId}…`}
                className="flex-1 px-3 py-1.5 rounded-lg bg-[var(--bg-color)] border border-[var(--glass-border)] text-xs text-[var(--text-color)] outline-none focus:border-[var(--accent-color)]"
              />
              <button type="submit" disabled={busy || !text.trim()}
                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-[var(--accent-color)] text-white text-xs disabled:opacity-40">
                <Send size={12} /> 发送
              </button>
            </form>
          )}
        </div>
      </div>
      {children.length > 0 && (
        <div className="mt-3 space-y-3">
          {children.map((child) => (
            <CommentItem
              key={child.id}
              comment={child}
              depth={depth + 1}
              currentUserId={currentUserId}
              busy={busy}
              onSubmitReply={onSubmitReply}
              onDelete={onDelete}
              onLike={onLike}
            />
          ))}
        </div>
      )}
    </div>
  );
}
