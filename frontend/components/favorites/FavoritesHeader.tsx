/**
 * FavoritesHeader - Header component for favorites sidebar
 * Matches HistoryHeader design for consistency
 */

import { Icons } from '@/components/ui/Icon';
import { Button } from '@/components/ui/shadcn/button';

interface FavoritesHeaderProps {
    onClose: () => void;
}

export function FavoritesHeader({ onClose }: FavoritesHeaderProps) {
    return (
        <header className="flex items-center justify-between mb-6 pb-4 border-b border-[var(--glass-border)]">
            <div className="flex items-center gap-3">
                <Icons.Heart size={24} className="text-[var(--accent-color)]" />
                <h2
                    id="favorites-sidebar-title"
                    className="text-xl font-semibold text-[var(--text-color)]"
                >
                    我的收藏
                </h2>
            </div>
            <Button variant="ghost"
                onClick={onClose}
                className="p-2 hover:bg-[var(--glass-bg)] rounded-full transition-colors cursor-pointer"
                aria-label="关闭"
            >
                <Icons.X size={24} className="text-[var(--text-color-secondary)]" />
            </Button>
        </header>
    );
}
