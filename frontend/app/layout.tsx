import React, { Suspense } from 'react';
import type { Metadata } from 'next';
import './globals.css';
import { ThemeProvider } from '@/components/ThemeProvider';
import { PlatformNav } from '@/components/PlatformNav';

export const metadata: Metadata = {
  title: 'BiLike · 通用视频平台',
  description: '基于 BiLike 后端 /api 契约的现代化视频平台',
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="zh-CN" suppressHydrationWarning>
      <body className="antialiased" suppressHydrationWarning>
        <ThemeProvider>
          <Suspense fallback={null}><PlatformNav /></Suspense>
          <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pb-20">{children}</main>
        </ThemeProvider>
      </body>
    </html>
  );
}
