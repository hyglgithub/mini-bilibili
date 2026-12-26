'use client';

import React, { Suspense } from 'react';
import { usePathname } from 'next/navigation';
import { PlatformNav } from '@/components/PlatformNav';

/**
 * 应用外壳：前台页面带顶部导航与定宽容器，登录页与管理端使用独立全宽布局。
 */
export function AppShell({ children }: Readonly<{ children: React.ReactNode }>) {
  const pathname = usePathname();
  const standalone = pathname === '/login' || pathname.startsWith('/admin');
  if (standalone) return <>{children}</>;

  return (
    <>
      <Suspense fallback={null}><PlatformNav /></Suspense>
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pb-20">{children}</main>
    </>
  );
}
