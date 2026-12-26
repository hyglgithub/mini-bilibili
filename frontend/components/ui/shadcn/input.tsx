import * as React from "react"
import { cn } from "@/lib/utils"

function Input({ className, type, ...props }: React.ComponentProps<"input">) {
  return (
    <input
      type={type}
      data-slot="input"
      className={cn(
        "h-9 w-full min-w-0 rounded-xl border-0 bg-[var(--surface-1)] px-3 py-1 text-base transition-[background,box-shadow] outline-none selection:bg-primary selection:text-primary-foreground file:inline-flex file:h-7 file:border-0 file:bg-transparent file:text-sm file:font-medium file:text-foreground placeholder:text-muted-foreground disabled:pointer-events-none disabled:cursor-not-allowed disabled:opacity-50 md:text-sm",
        "focus-visible:shadow-[var(--elev-1)] focus-visible:ring-[3px] focus-visible:ring-ring/30",
        "aria-invalid:ring-destructive/30",
        className
      )}
      {...props}
    />
  )
}

export { Input }
