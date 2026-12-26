'use client';

import { useAddSourceForm } from './hooks/useAddSourceForm';
import { Button } from '@/components/ui/shadcn/button';
import {
  Dialog, DialogContent, DialogHeader, DialogTitle,
} from '@/components/ui/shadcn/dialog';
import { Input } from '@/components/ui/shadcn/input';
import type { VideoSource } from '@/lib/types';

const inputProps = {
  spellCheck: false,
  autoCorrect: 'off' as const,
  autoCapitalize: 'off' as const,
  autoComplete: 'off' as const,
  'data-form-type': 'other',
  'data-lpignore': 'true',
  lang: 'en',
  translate: 'no' as const,
};

interface AddSourceModalProps {
  isOpen: boolean;
  onClose: () => void;
  onAdd: (source: VideoSource) => void;
  existingIds: string[];
  initialValues?: VideoSource | null;
}

export function AddSourceModal({ isOpen, onClose, onAdd, existingIds, initialValues }: AddSourceModalProps) {
  const { name, setName, customId, setCustomId, url, setUrl, error, handleSubmit, isEditing } = useAddSourceForm({
    isOpen,
    existingIds,
    onAdd,
    onClose,
    initialValues,
  });

  return (
    <Dialog open={isOpen} onOpenChange={(open) => { if (!open) onClose(); }}>
      <DialogContent className="sm:max-w-[480px]">
        <DialogHeader>
          <DialogTitle>{initialValues ? '编辑视频源' : '添加自定义源'}</DialogTitle>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-1.5">
            <label htmlFor="source-name" className="block text-sm font-medium">源名称</label>
            <Input
              id="source-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="例如：新视频源"
              className="h-10"
              {...inputProps}
            />
          </div>

          <div className="space-y-1.5">
            <label htmlFor="source-id" className="block text-sm font-medium">源 ID</label>
            <Input
              id="source-id"
              value={customId}
              onChange={(e) => setCustomId(e.target.value.toLowerCase().replace(/[^a-z0-9-]/g, ''))}
              placeholder="自动生成，可手动修改"
              disabled={isEditing}
              className="h-10"
              {...inputProps}
            />
            <p className="text-xs text-muted-foreground">
              用于唯一标识此源，仅支持小写字母、数字和连字符
            </p>
          </div>

          <div className="space-y-1.5">
            <label htmlFor="source-url" className="block text-sm font-medium">接口地址</label>
            <Input
              id="source-url"
              type="url"
              value={url}
              onChange={(e) => setUrl(e.target.value)}
              placeholder="https://example.com/api.php/provide/vod"
              className="h-10"
              {...inputProps}
            />
          </div>

          {error && (
            <p className="rounded-xl bg-destructive/10 px-3 py-2 text-sm text-destructive">{error}</p>
          )}

          <div className="flex gap-3 pt-2">
            <Button type="button" variant="outline" onClick={onClose} className="flex-1">取消</Button>
            <Button type="submit" className="flex-1">{initialValues ? '保存' : '添加'}</Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
}
