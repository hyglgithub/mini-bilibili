'use client';

import { useState } from 'react';
import { ThumbsUp, Trash2, MessageCircle, Send, ChevronDown, ChevronUp } from 'lucide-react';
import type { VideoCommentVO } from '@/lib/api/bilike';

interface Props {
  comment: VideoCommentVO;
  currentUserId: number;
  busy: boolean;
  onSubmitReply: (parent: VideoCommentVO, content: string) => Promise<void>;
  onDelete: (comment: VideoCommentVO) => Promise<void>;
  onLike: (comment: VideoCommentVO) => Promise<void>;
}

const PREVIEW_COUNT = 2;

function shortTime(value?: string | null): string {
  if (!value) return '';
  return value.replace('T', ' ').slice(5, 16);
}

function avatarChar(name?: string | null, userId?: number): string {
  return name?.trim() ? name.trim().slice(0, 1) : String(userId ?? '?').slice(-1);
}

interface RowProps {
  comment: VideoCommentVO;
  isReply: boolean;
  currentUserId: number;
  busy: boolean;
  replyingTo: VideoCommentVO | null;
  setReplyingTo: (c: VideoCommentVO | null) => void;
  text: string;
  setText: (v: string) => void;
  onSubmitReply: (parent: VideoCommentVO, content: string) => Promise<void>;
  onDelete: (comment: VideoCommentVO) => Promise<void>;
  onLike: (comment: VideoCommentVO) => Promise<void>;
}

function CommentRow({
  comment, isReply, currentUserId, busy, replyingTo, setReplyingTo,
  text, setText, onSubmitReply, onDelete, onLike,
}: RowProps) {
  const author = comment.userName || `用户${comment.userId}`;
  const isReplying = replyingTo?.id === comment.id;

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!text.trim()) return;
    await onSubmitReply(comment, text.trim());
    setText('');
    setReplyingTo(null);
  };

  return (
    <div className="flex items-start gap-2.5">
      <div
        className={`rounded-full bg-[var(--accent-color)]/15 text-[var(--accent-color)] flex items-center justify-center font-bold shrink-0 ${
          isReply ? 'w-6 h-6 text-[10px]' : 'w-8 h-8 text-xs'
        }`}
      >
        {avatarChar(comment.userName, comment.userId)}
      </div>
      <div className="flex-1 min-w-0">
        <div className="text-xs text-[var(--text-color-secondary)]">
          <span className="font-medium text-[var(--text-color)]">{author}</span>
          <span className="ml-2">{shortTime(comment.createTime)}</span>
        </div>
        <p className={`${isReply ? 'text-[13px]' : 'text-sm'} text-[var(--text-color)] mt-1 break-words leading-relaxed`}>
          {comment.replyUserName && (
            <span className="text-[var(--accent-color)] mr-1">回复 @{comment.replyUserName}：</span>
          )}
          {comment.content}
        </p>
        <div className="mt-1.5 flex items-center gap-3.5 text-[11px] text-[var(--text-color-secondary)]">
          <button disabled={busy} onClick={() => onLike(comment)}
            className="inline-flex items-center gap-1 hover:text-[var(--accent-color)]">
            <ThumbsUp size={11} /> {comment.likes || 0}
          </button>
          <button onClick={() => {
            setReplyingTo(isReplying ? null : comment);
            setText('');
          }} className="inline-flex items-center gap-1 hover:text-[var(--accent-color)]">
            <MessageCircle size={11} /> 回复
          </button>
          {currentUserId === comment.userId && (
            <button disabled={busy} onClick={() => onDelete(comment)}
              className="inline-flex items-center gap-1 hover:text-red-500">
              <Trash2 size={11} /> 删除
            </button>
          )}
        </div>
        {isReplying && (
          <form onSubmit={submit} className="mt-2 flex gap-2">
            <input
              autoFocus
              value={text}
              onChange={(e) => setText(e.target.value)}
              placeholder={`回复 @${author}…`}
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
  );
}

export function CommentItem({
  comment, currentUserId, busy, onSubmitReply, onDelete, onLike,
}: Props) {
  const [expanded, setExpanded] = useState(false);
  const [replyingTo, setReplyingTo] = useState<VideoCommentVO | null>(null);
  const [text, setText] = useState('');
  const replies = comment.children || [];
  const shown = expanded ? replies : replies.slice(0, PREVIEW_COUNT);

  const submitReply = async (parent: VideoCommentVO, content: string) => {
    await onSubmitReply(parent, content);
    setExpanded(true);
  };

  const rowProps = {
    currentUserId, busy, replyingTo, setReplyingTo, text, setText,
    onSubmitReply: submitReply, onDelete, onLike,
  };

  return (
    <div className="pb-4 border-b border-[var(--glass-border)] last:border-0">
      <CommentRow comment={comment} isReply={false} {...rowProps} />
      {replies.length > 0 && (
        <div className="mt-3 ml-11 pl-3 border-l border-[var(--glass-border)] space-y-3">
          {shown.map((reply) => (
            <CommentRow key={reply.id} comment={reply} isReply {...rowProps} />
          ))}
          {replies.length > PREVIEW_COUNT && (
            <button
              onClick={() => setExpanded((v) => !v)}
              className="inline-flex items-center gap-1 text-xs text-[var(--accent-color)] hover:underline"
            >
              {expanded ? <><ChevronUp size={13} /> 收起回复</> : <><ChevronDown size={13} /> 展开其余 {replies.length - PREVIEW_COUNT} 条回复</>}
            </button>
          )}
        </div>
      )}
    </div>
  );
}
