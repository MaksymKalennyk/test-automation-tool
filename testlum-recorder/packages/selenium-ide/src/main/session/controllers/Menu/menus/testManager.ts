import { Menu } from 'electron'
import { MenuComponent, Session } from 'main/types'

export const testManagerCommands: MenuComponent<[string[]]> =
  (session) => async (testIDs) => {
    return [
      {
        accelerator: 'CommandOrControl+Shift+Delete',
        click: async () => {
          await Promise.all(
            testIDs.map((testID) => session.api.tests.delete(testID))
          )
        },
        label: 'Delete test(s)',
      }
    ]
  }

const testManagerMenu = (session: Session) => async (testIDs: string[]) => {
  const menuItems = await testManagerCommands(session)(testIDs)
  return Menu.buildFromTemplate(menuItems)
}

export default testManagerMenu
