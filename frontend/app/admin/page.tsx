'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  LayoutDashboard,
  Users,
  Shield,
  Menu as MenuIcon,
  Video,
  MessageSquare,
  Tags,
  ArrowLeft,
  LogOut,
  ShieldCheck,
  ChevronRight,
} from 'lucide-react';
import './admin.css';
import { clearSession, getToken, getUsername } from '@/lib/api/bilike';
import { ADMIN_DENIED_EVENT } from '@/lib/api/admin';
import { Button } from '@/components/ui/shadcn/button';
import { type AdminTab } from '@/components/admin/AdminUI';
import { OverviewPanel } from '@/components/admin/OverviewPanel';
import { UsersPanel } from '@/components/admin/UsersPanel';
import { RolesPanel } from '@/components/admin/RolesPanel';
import { MenusPanel } from '@/components/admin/MenusPanel';
import { VideosPanel } from '@/components/admin/VideosPanel';
import { CommentsPanel } from '@/components/admin/CommentsPanel';
import { DictionariesPanel } from '@/components/admin/DictionariesPanel';

interface MenuEntry {
  key: AdminTab;
  label: string;
  desc: string;
  icon: typeof LayoutDashboard;
}

const MENU_GROUPS: { title: string; items: MenuEntry[] }[] = [
  { title: '工作台', items: [{ key: 'overview', label: '数据总览', desc: '平台核心指标与快捷入口', icon: LayoutDashboard }] },
  {
    title: '基础管理',
    items: [
      { key: 'users', label: '用户管理', desc: '账号增删改查、启停与角色分配', icon: Users },
      { key: 'roles', label: '角色权限', desc: '角色维护与菜单权限授权', icon: Shield },
      { key: 'menus', label: '菜单权限', desc: '权限标识与后台菜单配置', icon: MenuIcon },
    ],
  },
  {
    title: '内容治理',
    items: [
      { key: 'videos', label: '视频审核', desc: '发布、下架与限流管理', icon: Video },
      { key: 'comments', label: '评论治理', desc: '违规评论软删与恢复', icon: MessageSquare },
    ],
  },
  { title: '系统配置', items: [{ key: 'dictionaries', label: '字典维护', desc: '分区、类型与标签配置', icon: Tags }] },
];

const ALL_MENUS = MENU_GROUPS.flatMap((g) => g.items);

export default function AdminPage() {
  const router = useRouter();
  const [tab, setTab] = useState<AdminTab>('overview');
  const [user, setUser] = useState('');
  const [ready, setReady] = useState(false);
  const [forbidden, setForbidden] = useState(false);
  const [statsTick, setStatsTick] = useState(0);

  useEffect(() => {
    const requested = new URLSearchParams(window.location.search).get('tab');
    if (requested && ALL_MENUS.some((m) => m.key === requested)) {
      setTab(requested as AdminTab);
    }
    if (!getToken()) {
      router.replace('/login?next=/admin');
      return;
    }
    setUser(getUsername() || '管理员');
    setReady(true);
  }, [router]);

  useEffect(() => {
    const onDenied = (event: Event) => {
      const status = (event as CustomEvent<number>).detail;
      if (status === 401) {
        clearSession();
        router.replace('/login?next=/admin');
      } else {
        setForbidden(true);
      }
    };
    window.addEventListener(ADMIN_DENIED_EVENT, onDenied);
    return () => window.removeEventListener(ADMIN_DENIED_EVENT, onDenied);
  }, [router]);

  if (!ready) return null;

  if (forbidden) {
    return (
      <div className="admin-shell items-center justify-center p-6">
        <div className="bg-card rounded-2xl p-10 max-w-md text-center shadow-[var(--elev-2)]">
          <ShieldCheck size={38} className="mx-auto mb-3 text-primary" />
          <h2 className="text-lg font-semibold mb-1">无管理端访问权限</h2>
          <p className="text-sm text-muted-foreground mb-5">
            当前账号缺少 video:list 权限，请联系管理员在「角色权限」中授权。
          </p>
          <Button onClick={() => router.push('/')}>返回前台</Button>
        </div>
      </div>
    );
  }

  const selectTab = (next: AdminTab) => {
    setTab(next);
    window.history.replaceState(null, '', next === 'overview' ? '/admin' : `/admin?tab=${next}`);
  };

  const active = ALL_MENUS.find((m) => m.key === tab) || ALL_MENUS[0];
  const onChanged = () => setStatsTick((n) => n + 1);

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">
          <div className="admin-brand-logo"><ShieldCheck size={20} /></div>
          <div>
            <div className="admin-brand-title">BiLike 管理端</div>
            <div className="admin-brand-sub">管理控制台 · {user}</div>
          </div>
        </div>

        {MENU_GROUPS.map((group) => (
          <div key={group.title}>
            <div className="admin-menu-group">{group.title}</div>
            <div className="admin-menu-list">
              {group.items.map(({ key, label, icon: Icon }) => (
                <button
                  key={key}
                  type="button"
                  className={`admin-menu-item ${tab === key ? 'active' : ''}`}
                  onClick={() => selectTab(key)}
                >
                  <Icon size={16} />
                  {label}
                </button>
              ))}
            </div>
          </div>
        ))}

        <div className="admin-sidebar-footer">
          <button type="button" className="admin-menu-item" onClick={() => router.push('/')}>
            <ArrowLeft size={16} /> 返回前台
          </button>
          <button
            type="button"
            className="admin-menu-item"
            onClick={() => { clearSession(); router.replace('/login'); }}
          >
            <LogOut size={16} /> 退出登录
          </button>
        </div>
      </aside>

      <main className="admin-main">
        <header className="admin-topbar">
          <div className="admin-breadcrumb">
            <span>管理控制台</span>
            <ChevronRight size={14} />
            <strong>{active.label}</strong>
          </div>
          <div className="flex items-center gap-3">
            <Button variant="outline" size="sm" onClick={onChanged}>
              刷新数据
            </Button>
            <div className="inline-flex items-center gap-2 rounded-full bg-[var(--surface-2)] py-1 pl-1 pr-3 text-xs font-medium">
              <span className="admin-user-avatar">{user.slice(0, 1).toUpperCase()}</span>
              {user}
            </div>
          </div>
        </header>

        <div className="admin-content">
          <div className="mb-5">
            <h1 className="admin-page-title">{active.label}</h1>
            <p className="admin-page-desc">{active.desc}</p>
          </div>

          {tab === 'overview' && <OverviewPanel onNavigate={selectTab} refreshTick={statsTick} />}
          {tab === 'users' && <UsersPanel refreshTick={statsTick} onChanged={onChanged} />}
          {tab === 'roles' && <RolesPanel refreshTick={statsTick} onChanged={onChanged} />}
          {tab === 'menus' && <MenusPanel refreshTick={statsTick} onChanged={onChanged} />}
          {tab === 'videos' && <VideosPanel refreshTick={statsTick} onChanged={onChanged} />}
          {tab === 'comments' && <CommentsPanel refreshTick={statsTick} onChanged={onChanged} />}
          {tab === 'dictionaries' && <DictionariesPanel refreshTick={statsTick} />}
        </div>
      </main>
    </div>
  );
}
