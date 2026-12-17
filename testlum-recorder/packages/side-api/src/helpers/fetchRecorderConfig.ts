import { RecorderConfig } from '@seleniumhq/side-model'

export const fetchRecorderConfig = async (): Promise<RecorderConfig | null> => {
  try {
    const response = await fetch('http://localhost:50000/web/config', {
      method: 'GET',
      headers: { 'Content-Type': 'application/json' },
    })
    if (!response.ok) {
      console.error('Failed to fetch recorder config:', response.statusText)
      return null
    }
    const body = await response.json()
    return {
      projectBasePath: body.projectBasePath ?? '',
      scenarioPath: body.scenarioPath ?? '',
      baseUrl: body.baseUrl ?? '',
    }
  } catch (error) {
    console.error('Error fetching recorder config:', error)
    return null
  }
}
