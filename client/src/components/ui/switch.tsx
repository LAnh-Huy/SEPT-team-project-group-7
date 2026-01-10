"use client";

import * as React from "react";
import * as SwitchPrimitive from "@radix-ui/react-switch";

import { cn } from "./utils";

function Switch({
  className,
  ...props
}: React.ComponentProps<typeof SwitchPrimitive.Root>) {
  const isChecked = props.checked;
  
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
      <span style={{ 
        fontSize: '14px', 
        fontWeight: 600, 
        color: !isChecked ? '#dc2626' : '#9ca3af',
        minWidth: '55px',
        textAlign: 'right',
      }}>
        Inactive
      </span>
      <SwitchPrimitive.Root
        data-slot="switch"
        className={cn(
          "peer inline-flex shrink-0 cursor-pointer items-center rounded-full transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50",
          className,
        )}
        style={{
          width: '44px',
          height: '24px',
          backgroundColor: isChecked ? '#22c55e' : '#ef4444',
          border: `2px solid ${isChecked ? '#16a34a' : '#dc2626'}`,
          borderRadius: '12px',
          position: 'relative',
        }}
        {...props}
      >
        <SwitchPrimitive.Thumb
          data-slot="switch-thumb"
          style={{
            display: 'block',
            width: '18px',
            height: '18px',
            backgroundColor: '#ffffff',
            borderRadius: '50%',
            boxShadow: '0 2px 4px rgba(0,0,0,0.3)',
            transition: 'transform 0.2s',
            transform: isChecked ? 'translateX(22px)' : 'translateX(2px)',
          }}
        />
      </SwitchPrimitive.Root>
      <span style={{ 
        fontSize: '14px', 
        fontWeight: 600, 
        color: isChecked ? '#16a34a' : '#9ca3af',
        minWidth: '45px',
      }}>
        Active
      </span>
    </div>
  );
}

export { Switch };
