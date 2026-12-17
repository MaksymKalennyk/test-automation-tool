import MuiAppBar, { AppBarProps } from '@mui/material/AppBar'
import { styled } from '@mui/material/styles'
import { useEffect, useState } from 'react'

const MIN_DRAWER_WIDTH = 200
const MAX_DRAWER_WIDTH = 600
const LOCAL_STORAGE_KEY = 'drawerWidth'
const INITIAL_DRAWER_WIDTH = 250

const AppBarCore = styled(MuiAppBar, {
  shouldForwardProp: (prop) => prop !== 'openDrawer',
})<AppBarProps & { openDrawer: boolean }>(({ theme, openDrawer }) => {
  const [drawerWidth, setDrawerWidth] = useState(INITIAL_DRAWER_WIDTH)

  // Sync drawer width with local storage
  useEffect(() => {
    const storedWidth = parseInt(localStorage.getItem(LOCAL_STORAGE_KEY) || `${INITIAL_DRAWER_WIDTH}`, 10)
    setDrawerWidth(Math.min(MAX_DRAWER_WIDTH, Math.max(MIN_DRAWER_WIDTH, storedWidth)))

    const handleStorageChange = (event: StorageEvent) => {
      if (event.key === LOCAL_STORAGE_KEY) {
        const newWidth = parseInt(event.newValue || `${INITIAL_DRAWER_WIDTH}`, 10)
        setDrawerWidth(Math.min(MAX_DRAWER_WIDTH, Math.max(MIN_DRAWER_WIDTH, newWidth)))
      }
    }

    window.addEventListener('storage', handleStorageChange)
    return () => window.removeEventListener('storage', handleStorageChange)
  }, [])

  return {
    display: 'flex',
    flexDirection: 'row',
    transition: theme.transitions.create(['margin', 'width'], {
      easing: theme.transitions.easing.sharp,
      duration: theme.transitions.duration.leavingScreen,
    }),
    ...(openDrawer && {
      width: `calc(100% - ${drawerWidth}px)`,
      marginLeft: `${drawerWidth}px`,
      transition: theme.transitions.create(['margin', 'width'], {
        easing: theme.transitions.easing.easeOut,
        duration: theme.transitions.duration.enteringScreen,
      }),
    }),
  }
})

export default AppBarCore