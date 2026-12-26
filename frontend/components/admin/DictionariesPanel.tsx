'use client';

import { useCallback, useEffect, useState } from 'react';
import { Plus, Pencil, Check, X, Layers } from 'lucide-react';
import { admin, type AdminDictionaryItem, type DictionaryKind } from '@/lib/api/admin';
import { AdminNote, errorMessage } from '@/components/admin/AdminUI';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Badge } from '@/components/ui/shadcn/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/shadcn/card';

const KINDS: { key: DictionaryKind; label: string; desc: string }[] = [
  { key: 'section', label: '视频分区', desc: '首页分区筛选与投稿分类' },
  { key: 'type', label: '视频类型', desc: '内容类型标签' },
  { key: 'tag', label: '视频标签', desc: '推荐算法与内容标签' },
];

export function DictionariesPanel({ refreshTick }: { refreshTick: number }) {
  const [items, setItems] = useState<Record<DictionaryKind, AdminDictionaryItem[]>>({ section: [], type: [], tag: [] });
  const [draft, setDraft] = useState<Record<DictionaryKind, string>>({ section: '', type: '', tag: '' });
  const [editing, setEditing] = useState<Record<number, string>>({});
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setError('');
    try {
      const [section, type, tag] = await Promise.all([
        admin.dictionaries('section'),
        admin.dictionaries('type'),
        admin.dictionaries('tag'),
      ]);
      setItems({ section, type, tag });
    } catch (err) {
      setError(errorMessage(err));
    }
  }, []);

  useEffect(() => { load(); }, [load, refreshTick]);

  const run = async (fn: () => Promise<void>, success: string) => {
    setBusy(true);
    setError('');
    setNotice('');
    try {
      await fn();
      setNotice(success);
      await load();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const create = (kind: DictionaryKind) => {
    const name = draft[kind].trim();
    if (!name) return;
    void run(async () => {
      await admin.createDictionary(kind, name);
      setDraft((prev) => ({ ...prev, [kind]: '' }));
    }, `已新增「${name}」`);
  };

  const rename = (kind: DictionaryKind, id: number) => {
    const name = (editing[id] ?? '').trim();
    if (!name) return;
    void run(async () => {
      await admin.renameDictionary(kind, id, name);
      setEditing((prev) => {
        const next = { ...prev };
        delete next[id];
        return next;
      });
    }, `已重命名为「${name}」`);
  };

  return (
    <div className="space-y-4">
      <AdminNote text={error} />
      <AdminNote text={notice} kind="success" />
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        {KINDS.map(({ key, label, desc }) => (
          <Card key={key}>
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Layers size={16} className="text-primary" />
                  <CardTitle className="text-base">{label}</CardTitle>
                </div>
                <Badge variant="secondary" className="text-xs">{items[key].length} 项</Badge>
              </div>
              <CardDescription className="text-xs">{desc}</CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="admin-checkbox-list">
                {items[key].map((item) => (
                  <div key={item.id} className="admin-checkbox-row">
                    <span className="admin-mono text-xs text-muted-foreground w-7">#{item.id}</span>
                    {editing[item.id] !== undefined ? (
                      <>
                        <Input
                          className="h-7 flex-1 text-xs"
                          value={editing[item.id]}
                          onChange={(e) => setEditing((prev) => ({ ...prev, [item.id]: e.target.value }))}
                          onKeyDown={(e) => { if (e.key === 'Enter') rename(key, item.id); }}
                        />
                        <Button size="xs" disabled={busy} onClick={() => rename(key, item.id)}><Check size={12} /></Button>
                        <Button variant="ghost" size="xs" onClick={() => setEditing((prev) => {
                          const next = { ...prev };
                          delete next[item.id];
                          return next;
                        })}><X size={12} /></Button>
                      </>
                    ) : (
                      <>
                        <span className="flex-1">{item.name}</span>
                        <Button variant="ghost" size="xs" onClick={() => setEditing((prev) => ({ ...prev, [item.id]: item.name }))}>
                          <Pencil size={12} />
                        </Button>
                      </>
                    )}
                  </div>
                ))}
              </div>
              <div className="flex gap-2">
                <Input
                  className="flex-1"
                  placeholder={`新增${label}`}
                  value={draft[key]}
                  onChange={(e) => setDraft((prev) => ({ ...prev, [key]: e.target.value }))}
                  onKeyDown={(e) => { if (e.key === 'Enter') create(key); }}
                />
                <Button size="sm" disabled={busy} onClick={() => create(key)}><Plus size={14} /> 新增</Button>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
