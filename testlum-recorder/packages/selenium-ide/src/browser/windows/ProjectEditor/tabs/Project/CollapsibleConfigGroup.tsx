import React, { FC, useState } from 'react'
import { Collapse, Stack, Typography, IconButton } from '@mui/material'
import { ChevronRight, ExpandMore } from '@mui/icons-material'

interface CollapsibleConfigGroupProps {
  title: string
  children: React.ReactNode
}

const CollapsibleConfigGroup: FC<CollapsibleConfigGroupProps> = ({ title, children }) => {
  const [expanded, setExpanded] = useState(true)

  return (
    <Stack spacing={1}>
      <Stack direction="row" alignItems="center" spacing={1}>
        <IconButton size="small" onClick={() => setExpanded(!expanded)}>
          {expanded ? <ExpandMore /> : <ChevronRight />}
        </IconButton>
        <Typography variant="subtitle1" onClick={() => setExpanded(!expanded)} style={{ cursor: 'pointer' }}>
          {title}
        </Typography>
      </Stack>
      <Collapse in={expanded} timeout="auto" unmountOnExit>
        <Stack spacing={1} pl={4}>
          {children}
        </Stack>
      </Collapse>
    </Stack>
  )
}

export default CollapsibleConfigGroup
