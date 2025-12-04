import React, { useState } from 'react'

const FALLBACK_IMG_SRC = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600'

export function ImageWithFallback(props: React.ImgHTMLAttributes<HTMLImageElement>) {
  const [didError, setDidError] = useState(false)

  const handleError = () => {
    if (!didError) {
      setDidError(true)
    }
  }

  const { src, alt, style, className, ...rest } = props

  return (
    <img 
      src={didError ? FALLBACK_IMG_SRC : src} 
      alt={alt} 
      className={className} 
      style={style} 
      {...rest} 
      onError={handleError} 
    />
  )
}
