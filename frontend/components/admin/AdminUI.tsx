'use client';

import type { ReactNode } from 'react';
import { ChevronLeft, ChevronRight, AlertCircle, CheckCircle2 } from 'lucide-react';
import { Button } from '@/components/ui/shadcn/button';
import { Badge } from '@/components/ui/shadcn/badge';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/shadcn/dialog';
import { Label } from '@/components/ui/shadcn/label';

export type NoteKind = 'error' | 'success';
export type AdminTab = 'overview' | 'users' | 'roles' | 'menus' | 'videos' | 'comments' | 'dictionaries';

export function AdminNote({ text, kind = 'error' }: { text: string; kind?: NoteKind }) {
  if (!text) return null;
  return (
    <div className={`admin-note ${kind}`} role="status">
      <span className="inline-flex items-center gap-2">
        {kind === 'error' ? <AlertCircle size={15} /> : <CheckCircle2 size={15} />}
        {text}
      </span>
    </div>
  );
}

export function StatusBadge({ label, tone }: { label: string; tone: Tone }) {
  const toneClass: Record<Tone, string> = {
    ok: 'bg-emerald-500/14 text-emerald-700 dark:text-emerald-300',
    warn: 'bg-amber-500/16 text-amber-700 dark:text-amber-300',
    danger: 'bg-red-500/14 text-red-700 dark:text-red-300',
    muted: 'bg-[var(--surface-2)] text-muted-foreground',
    info: 'bg-[var(--accent)] text-primary',
  };
  return (
    <Badge variant="outline" className={toneClass[tone]}>
      <span
        className="size-1.5 rounded-full bg-current"
        aria-hidden="true"
      />
      {label}
    </Badge>
  );
}

export type Tone = 'ok' | 'warn' | 'danger' | 'muted' | 'info';

export function Pager({
  page,
  pageSize,
  counts,
  onChange,
}: {
  page: number;
  pageSize: number;
  counts: number;
  onChange: (page: number) => void;
}) {
  const totalPages = Math.max(1, Math.ceil(counts / pageSize));
  const from = counts === 0 ? 0 : (page - 1) * pageSize + 1;
  const to = Math.min(counts, page * pageSize);
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 bg-[var(--surface-1)] text-xs text-muted-foreground">
      <span>
        显示 <strong className="text-foreground">{from}-{to}</strong> 条，共 <strong className="text-foreground">{counts}</strong> 条
      </span>
      <div className="flex items-center gap-2">
        <span>第 {page} / {totalPages} 页</span>
        <Button variant="outline" size="sm" disabled={page <= 1} onClick={() => onChange(page - 1)}>
          <ChevronLeft size={14} /> 上一页
        </Button>
        <Button variant="outline" size="sm" disabled={page >= totalPages} onClick={() => onChange(page + 1)}>
          下一页 <ChevronRight size={14} />
        </Button>
      </div>
    </div>
  );
}

export function Field({ label, children, hint }: { label: string; children: ReactNode; hint?: string }) {
  return (
    <div className="space-y-1.5">
      <Label className="text-xs font-medium text-foreground">{label}</Label>
      {children}
      {hint && <p className="text-[11px] text-muted-foreground">{hint}</p>}
    </div>
  );
}

export function ConfirmDialog({
  open,
  onOpenChange,
  title,
  description,
  confirmText = '确认删除',
  onConfirm,
  busy = false,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description: string;
  confirmText?: string;
  onConfirm: () => void;
  busy?: boolean;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[420px]">
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription>{description}</DialogDescription>
        </DialogHeader>
        <DialogFooter className="gap-2">
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={busy}>取消</Button>
          <Button variant="destructive" onClick={onConfirm} disabled={busy}>{confirmText}</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

export function errorMessage(err: unknown): string {
  return err instanceof Error ? err.message : String(err);
}
