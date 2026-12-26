'use client';

import Link from 'next/link';
import { usePathname, useRouter, useSearchParams } from 'next/navigation';
import { useEffect, useState } from 'react';
import { ThemeSwitcher } from '@/components/ThemeSwitcher';
import { clearSession, getUsername, getToken } from '@/lib/api/bilike';
import { Film, Upload, Bookmark, LogOut, LogIn, Search, ShieldCheck } from 'lucide-react';

export function PlatformNav() {
  const pathname = usePathname();
  const router = useRouter();
  const searchParams = useSearchParams();
  const [user, setUser] = useState('');
  const [search, setSearch] = useState('');
  const [isAdmin, setIsAdmin] = useState(false);

  useEffect(() => {
    const sync = () => setUser(getToken() ? getUsername() || '已登录' : '');
    sync();
    window.addEventListener('bilike-session', sync);
    return () => window.removeEventListener('bilike-session', sync);
  }, [pathname]);

  useEffect(() => { setSearch(searchParams.get('q') || ''); }, [searchParams]);

  useEffect(() => {
    if (!user) { setIsAdmin(false); return; }
    let cancelled = false;
    fetch('/api/admin/overview', { headers: { Authorization: `Bearer ${getToken()}` } })
      .then((r) => { if (!cancelled) setIsAdmin(r.ok); })
      .catch(() => { if (!cancelled) setIsAdmin(false); });
    return () => { cancelled = true; };
  }, [user, pathname]);

  if (pathname === '/login') return null;

  const navItems = [
    { href: '/', label: '首页', icon: Film, adminOnly: false },
    { href: '/upload', label: '投稿', icon: Upload, adminOnly: false },
    { href: '/favorites', label: '收藏', icon: Bookmark, adminOnly: false },
    { href: '/admin', label: '管理端', icon: ShieldCheck, adminOnly: true },
  ].filter((item) => !item.adminOnly || isAdmin);

  return (
    <nav className="sticky top-0 z-[2000] pt-3 pb-2">
      <div className="max-w-7xl mx-auto px-4">
        <div className="bg-[var(--surface-1)] shadow-[var(--elev-1)] px-3 sm:px-5 py-2.5 rounded-2xl">
          <div className="flex items-center justify-between gap-3">
            <Link href="/" className="flex items-center gap-2.5 shrink-0">
              <div className="w-9 h-9 rounded-xl bg-[linear-gradient(135deg,var(--primary),color-mix(in_srgb,var(--primary)_72%,#7c5cff))] flex items-center justify-center text-white shadow-[var(--elev-brand)]">
                <Film size={18} />
              </div>
              <div className="flex flex-col leading-tight">
                <span className="text-lg font-bold text-[var(--text-color)]">BiLike</span>
                <span className="text-[10px] text-[var(--text-color-secondary)] hidden sm:block">通用视频平台</span>
              </div>
            </Link>

            <form
              className="flex-1 max-w-md flex items-center gap-2 bg-[var(--surface-2)] rounded-[var(--radius-full)] px-3 py-1.5"
              onSubmit={(e) => {
                e.preventDefault();
                window.location.href = search.trim() ? `/?q=${encodeURIComponent(search.trim())}` : '/';
              }}
            >
              <Search size={15} className="text-[var(--text-color-secondary)] shrink-0" />
              <input
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="搜索视频标题"
                className="bg-transparent outline-none text-sm text-[var(--text-color)] w-full placeholder:text-[var(--text-color-secondary)]"
              />
            </form>

            <div className="flex items-center gap-1.5 shrink-0">
              {navItems.map(({ href, label, icon: Icon }) => (
                <Link
                  key={href}
                  href={href}
                  className={`flex items-center gap-1.5 px-2.5 sm:px-3 py-1.5 rounded-[var(--radius-full)] text-xs sm:text-sm transition-all ${
                    pathname === href
                      ? 'bg-[linear-gradient(135deg,var(--primary),color-mix(in_srgb,var(--primary)_72%,#7c5cff))] text-white shadow-[var(--elev-brand)]'
                      : 'text-[var(--text-color)] hover:bg-[var(--surface-2)]'
                  }`}
                >
                  <Icon size={15} />
                  <span className="hidden sm:inline">{label}</span>
                </Link>
              ))}
              <ThemeSwitcher />
              {user ? (
                <button
                  onClick={() => { clearSession(); window.dispatchEvent(new Event('bilike-session')); router.replace('/login'); router.refresh(); }}
                  className="flex items-center gap-1.5 px-2.5 py-1.5 rounded-[var(--radius-full)] bg-[var(--surface-2)] text-xs text-[var(--text-color)] hover:bg-[var(--surface-3)]"
                  title={`退出 ${user}`}
                >
                  <LogOut size={15} />
                  <span className="hidden md:inline max-w-[72px] truncate">{user}</span>
                </button>
              ) : (
                <Link
                  href={pathname === '/login' ? '/login' : `/login?next=${encodeURIComponent(pathname)}`}
                  className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-[var(--radius-full)] text-xs transition-all ${
                    pathname === '/login'
                      ? 'bg-[linear-gradient(135deg,var(--primary),color-mix(in_srgb,var(--primary)_72%,#7c5cff))] text-white shadow-[var(--elev-brand)]'
                      : 'bg-[var(--surface-2)] text-[var(--text-color)] hover:bg-[var(--surface-3)]'
                  }`}
                >
                  <LogIn size={15} />
                  <span className="hidden sm:inline">登录</span>
                </Link>
              )}
            </div>
          </div>
        </div>
      </div>
    </nav>
  );
}
