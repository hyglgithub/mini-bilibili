'use client';

import { useState } from 'react';
import { bilike, getToken } from '@/lib/api/bilike';
import { Upload, CheckCircle2, AlertCircle, FileVideo, Image as ImageIcon } from 'lucide-react';

export default function UploadPage() {
  const [form, setForm] = useState({
    title: '',
    videoPath: '',
    coverImage: '',
    sectionId: 1,
    type: 0,
    duration: 60,
    tags: '',
    description: '',
  });
  const [videoFile, setVideoFile] = useState<File | null>(null);
  const [coverFile, setCoverFile] = useState<File | null>(null);
  const [msg, setMsg] = useState('');
  const [ok, setOk] = useState(false);
  const [busy, setBusy] = useState(false);

  const set = (key: keyof typeof form, value: string | number) => setForm((f) => ({ ...f, [key]: value }));

  const uploadFile = async (file: File) => {
    const media = await bilike.uploadMedia(file);
    return bilike.playUrl(media.id);
  };

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMsg('');
    setOk(false);
    if (!getToken()) { setMsg('请先登录'); return; }
    if (!videoFile && !form.videoPath.trim()) { setMsg('请选择视频文件或填写视频地址'); return; }
    setBusy(true);
    try {
      let videoPath = form.videoPath.trim();
      if (videoFile) {
        setMsg('正在上传视频…');
        videoPath = await uploadFile(videoFile);
      }
      let coverImage = form.coverImage.trim();
      if (coverFile) {
        setMsg('正在上传封面…');
        coverImage = await uploadFile(coverFile);
      }
      await bilike.addVideo({
        title: form.title,
        videoPath,
        coverImage: coverImage || undefined,
        sectionId: Number(form.sectionId),
        type: Number(form.type),
        duration: Number(form.duration),
        tags: form.tags ? form.tags.split(/[,，\s]+/).filter(Boolean) : [],
        description: form.description || undefined,
      });
      setOk(true);
      setMsg('投稿成功！可在首页查看并播放');
      setVideoFile(null);
      setCoverFile(null);
      setForm({ title: '', videoPath: '', coverImage: '', sectionId: 1, type: 0, duration: 60, tags: '', description: '' });
    } catch (err) {
      setMsg(err instanceof Error ? err.message : String(err));
    } finally {
      setBusy(false);
    }
  };

  const field = 'w-full px-3.5 py-2.5 rounded-xl bg-[var(--bg-color)] border border-[var(--glass-border)] text-sm text-[var(--text-color)] outline-none focus:border-[var(--accent-color)]';

  return (
    <div className="pt-6 max-w-2xl mx-auto">
      <section className="rounded-[var(--radius-2xl)] bg-[var(--glass-bg)] border border-[var(--glass-border)] p-6 shadow-[var(--shadow-sm)] backdrop-blur-xl">
        <h1 className="flex items-center gap-2 text-xl font-bold text-[var(--text-color)] mb-5">
          <Upload size={20} className="text-[var(--accent-color)]" /> 视频投稿
        </h1>
        <form onSubmit={submit} className="space-y-4">
          <label className="block text-sm text-[var(--text-color)]">
            标题 *
            <input required value={form.title} onChange={(e) => set('title', e.target.value)} className={`mt-1 ${field}`} placeholder="给视频起个标题" />
          </label>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label className="block text-sm text-[var(--text-color)]">
              <span className="flex items-center gap-1.5"><FileVideo size={14} /> 上传视频文件</span>
              <input type="file" accept="video/*" onChange={(e) => setVideoFile(e.target.files?.[0] || null)}
                className={`mt-1 ${field} file:mr-3 file:px-2 file:py-1 file:rounded-lg file:border-0 file:bg-[var(--accent-color)]/15 file:text-[var(--accent-color)]`} />
            </label>
            <label className="block text-sm text-[var(--text-color)]">
              <span className="flex items-center gap-1.5"><ImageIcon size={14} /> 上传封面（可选）</span>
              <input type="file" accept="image/*" onChange={(e) => setCoverFile(e.target.files?.[0] || null)}
                className={`mt-1 ${field} file:mr-3 file:px-2 file:py-1 file:rounded-lg file:border-0 file:bg-[var(--accent-color)]/15 file:text-[var(--accent-color)]`} />
            </label>
          </div>
          <label className="block text-sm text-[var(--text-color)]">
            或直接使用视频地址（未选择文件时生效）
            <input value={form.videoPath} onChange={(e) => set('videoPath', e.target.value)} className={`mt-1 ${field}`} placeholder="https://.../video.mp4 或 /media/flower.mp4" />
          </label>
          <div className="grid grid-cols-2 gap-4">
            <label className="block text-sm text-[var(--text-color)]">
              分区 ID *
              <input required type="number" min={1} value={form.sectionId} onChange={(e) => set('sectionId', Number(e.target.value))} className={`mt-1 ${field}`} />
            </label>
            <label className="block text-sm text-[var(--text-color)]">
              类型
              <select value={form.type} onChange={(e) => set('type', Number(e.target.value))} className={`mt-1 ${field}`}>
                <option value={0}>自制</option>
                <option value={1}>转载</option>
              </select>
            </label>
            <label className="block text-sm text-[var(--text-color)]">
              时长（秒）
              <input type="number" min={1} value={form.duration} onChange={(e) => set('duration', Number(e.target.value))} className={`mt-1 ${field}`} />
            </label>
            <label className="block text-sm text-[var(--text-color)]">
              封面地址（可选）
              <input value={form.coverImage} onChange={(e) => set('coverImage', e.target.value)} className={`mt-1 ${field}`} placeholder="留空使用默认封面" />
            </label>
          </div>
          <label className="block text-sm text-[var(--text-color)]">
            标签（逗号分隔）
            <input value={form.tags} onChange={(e) => set('tags', e.target.value)} className={`mt-1 ${field}`} placeholder="Java, Spring Boot" />
          </label>
          <label className="block text-sm text-[var(--text-color)]">
            简介
            <textarea rows={3} value={form.description} onChange={(e) => set('description', e.target.value)} className={`mt-1 ${field}`} placeholder="介绍一下这个视频" />
          </label>
          <button type="submit" disabled={busy}
            className="w-full py-3 rounded-xl bg-[var(--accent-color)] text-white font-medium hover:opacity-90 disabled:opacity-40 transition-opacity">
            {busy ? (msg || '提交中…') : '发布视频'}
          </button>
        </form>
        {msg && (
          <div className={`mt-4 flex items-center gap-2 text-sm ${ok ? 'text-emerald-500' : 'text-[var(--accent-color)]'}`}>
            {ok ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />} {msg}
          </div>
        )}
      </section>
    </div>
  );
}
