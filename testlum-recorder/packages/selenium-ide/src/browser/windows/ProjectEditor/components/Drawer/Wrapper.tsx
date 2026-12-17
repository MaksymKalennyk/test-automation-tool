import Divider from '@mui/material/Divider'
import MuiDrawer, { DrawerProps } from '@mui/material/Drawer'
import IconButton from '@mui/material/IconButton'
import ChevronLeft from '@mui/icons-material/ChevronLeft'
import React, { useState, useRef, useEffect } from 'react'
import DrawerWrapperHeader from './Header'

const MIN_DRAWER_WIDTH = 200
const MAX_DRAWER_WIDTH = 600
const INITIAL_DRAWER_WIDTH = 250
const LOCAL_STORAGE_KEY = 'drawerWidth'

export interface DrawerWrapperProps extends DrawerProps {
  footerID: string
  header: React.ReactNode
  open: boolean
  setOpen: (b: boolean) => void
}

const DrawerWrapper: React.FC<DrawerWrapperProps> = ({
                                                       children,
                                                       header = null,
                                                       open,
                                                       setOpen,
                                                     }) => {
  const [drawerWidth, setDrawerWidth] = useState(INITIAL_DRAWER_WIDTH)
  const isResizing = useRef(false)

  // Load initial width from local storage
  useEffect(() => {
    const storedWidth = parseInt(localStorage.getItem(LOCAL_STORAGE_KEY) || `${INITIAL_DRAWER_WIDTH}`, 10)
    setDrawerWidth(Math.min(MAX_DRAWER_WIDTH, Math.max(MIN_DRAWER_WIDTH, storedWidth)))
  }, [])

  // Handle the start of the resizing
  const handleMouseDown = (e: React.MouseEvent) => {
    isResizing.current = true
    const startX = e.clientX
    const startWidth = drawerWidth

    const handleMouseMove = (moveEvent: MouseEvent) => {
      if (isResizing.current) {
        const newWidth = Math.max(
          MIN_DRAWER_WIDTH,
          Math.min(MAX_DRAWER_WIDTH, startWidth + moveEvent.clientX - startX)
        )
        setDrawerWidth(newWidth)
        localStorage.setItem(LOCAL_STORAGE_KEY, `${newWidth}`)
      }
    }

    const handleMouseUp = () => {
      isResizing.current = false
      document.removeEventListener('mousemove', handleMouseMove)
      document.removeEventListener('mouseup', handleMouseUp)
    }

    document.addEventListener('mousemove', handleMouseMove)
    document.addEventListener('mouseup', handleMouseUp)
  }

  return (
    <MuiDrawer
      variant="persistent"
      anchor="left"
      open={open}
      sx={{
        width: drawerWidth,
        flexShrink: 0,
        '& .MuiDrawer-paper': {
          boxSizing: 'border-box',
          width: drawerWidth,
          height: 'calc(100% - 150px)',
        },
      }}
    >
      <DrawerWrapperHeader>
        <IconButton onClick={() => setOpen(false)}>
          <ChevronLeft />
        </IconButton>
        <span className="flex flex-1">{header}</span>
      </DrawerWrapperHeader>
      <Divider sx={{ position: 'sticky', top: '46px' }} />
      {children}
      {/* Resizer handle */}
      <div
        style={{
          width: '2px',
          cursor: 'ew-resize',
          position: 'absolute',
          top: 0,
          bottom: 0,
          right: 0,
          zIndex: 1000,
          backgroundColor: '#ccc',
          transition: 'background-color 0.2s',
        }}
        onMouseDown={handleMouseDown}
        onMouseEnter={(e) => (e.currentTarget.style.backgroundColor = '#aaa')}
        onMouseLeave={(e) => (e.currentTarget.style.backgroundColor = '#ccc')}
      />
    </MuiDrawer>
  )
}

export default DrawerWrapper