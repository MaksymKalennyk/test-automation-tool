import { useEffect } from 'react'
import renderWhenReady from 'browser/helpers/renderWhenReady'

const ProjectEditor = () => {
  useEffect(() => {
    const autoInitialize = async () => {
      try {
          await window.sideAPI.projects.new();
      } catch (error) {
        console.error('Auto-initialization failed:', error)
      }
    }

    autoInitialize()
  }, [])

  return null
}

renderWhenReady(ProjectEditor)
