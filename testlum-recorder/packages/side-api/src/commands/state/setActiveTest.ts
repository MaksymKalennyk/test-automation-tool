import { Mutator } from '../../types/base'
import {hasID} from "../../helpers";
import {loadingID} from "../../constants";

/**
 * Sets the active test for the test editor
 */
export type Shape = (testID: string) => Promise<void>

export const mutator: Mutator<Shape> = (
  session,
  { params: [activeTestID] }
) => {
  const activeTestPath = session.project.tests.find(hasID(activeTestID))?.filePath as string
  return ({
  ...session,
  state: {
    ...session.state,
    activeTestID,
    activeTestPath,
    webId: loadingID,
    editor: {
      ...session.state.editor,
      selectedCommandIndexes: [0],
    },
  },
})}
