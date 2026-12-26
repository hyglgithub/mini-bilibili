'use client';

import { Suspense, useEffect, useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { Film, LogIn, Loader2 } from 'lucide-react';
import { bilike, getToken, setSession } from '@/lib/api/bilike';
import { Button } from '@/components/ui/shadcn/button';
import { Input } from '@/components/ui/shadcn/input';
import { Label } from '@/components/ui/shadcn/label';

function LoginForm() {
  const router = useRouter();
  const params = useSearchParams();
  const rawNext = params.get('next') || '/';
  const next = rawNext.startsWith('/') && !rawNext.startsWith('//') && rawNext !== '/login' ? rawNext : '/';

  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('123456');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (getToken()) router.replace(next);
  }, [next, router]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const data = await bilike.login(username.trim(), password);
      setSession(data.token, username.trim());
      window.dispatchEvent(new Event('bilike-session'));
      router.replace(next);
      router.refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : String(err));
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-[calc(100vh-140px)] flex items-center justify-center py-10">
      <div className="w-full max-w-[400px] bg-[var(--surface-1)] rounded-2xl shadow-[var(--elev-2)] p-7 sm:p-9">
        <div className="flex flex-col items-center text-center mb-8">
          <div className="w-14 h-14 rounded-2xl bg-[linear-gradient(135deg,var(--primary),color-mix(in_srgb,var(--primary)_72%,#7c5cff))] flex items-center justify-center text-white shadow-[var(--elev-brand)] mb-4">
            <Film size={26} />
          </div>
          <h1 className="text-2xl font-bold text-[var(--text-color)]">登录 BiLike</h1>
          <p className="mt-1.5 text-xs text-[var(--text-color-secondary)]">登录后即可点赞、投币、收藏、评论与投稿</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-1.5">
            <Label htmlFor="login-username" className="text-xs font-medium">用户名</Label>
            <Input
              id="login-username"
              autoComplete="username"
              required
              autoFocus
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="请输入用户名"
              className="h-10 bg-[var(--surface-2)]"
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="login-password" className="text-xs font-medium">密码</Label>
            <Input
              id="login-password"
              type="password"
              autoComplete="current-password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="请输入密码"
              className="h-10 bg-[var(--surface-2)]"
            />
          </div>

          {error && (
            <div className="px-3 py-2 rounded-xl bg-[var(--destructive-soft)] text-xs text-[var(--destructive)]">
              {error}
            </div>
          )}

          <Button type="submit" disabled={submitting} className="w-full h-10">
            {submitting ? <Loader2 size={16} className="animate-spin" /> : <LogIn size={16} />}
            {submitting ? '登录中' : '登录'}
          </Button>
        </form>

        <p className="mt-6 text-center text-[11px] text-[var(--text-color-secondary)]">
          开发测试账号：admin / 123456
        </p>
      </div>
    </div>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={null}>
      <LoginForm />
    </Suspense>
  );
}
