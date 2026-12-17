import { CommandShape } from "@seleniumhq/side-model";

export const setField =
  <T = string>(name: string) => (testID: string, commandID: string) => (value: T) => {
    window.sideAPI.tests.updateStep(testID, commandID, {
      [name]: value,
    })
  }

export const updateACField =
  (name: string) =>
  (testID: string, commandID: string) =>
  (_e: any, v: any) => {
    window.sideAPI.tests.updateStep(testID, commandID, {
      [name]: v.id,
    })
  }

// export const updateField =
//   (name: string) => (testID: string, commandID: string) => (e: any) => {
//     window.sideAPI.tests.updateStep(testID, commandID, {
//       [name]: e?.target?.value ?? "",
//     })
//   }
export const updateField =
  (name: string, attributeName?: string) =>
  (testID: string, commandID: string) =>
  (e: any) => {
  const updateObject: Partial<CommandShape> = {};
  const effectiveAttributeName = attributeName || name;

  // If name is 'comment', keep the original structure
  if (name === "comment" || name === "locatorId" || name === "locatorFile") {
    updateObject[name] = e?.target?.value;
  } else {
    // Create an object with the 'arguments' property
    updateObject.attributes = [
      {
        name: effectiveAttributeName,
        value: e?.target?.value,
      },
    ];
  }

  if (name === "index") {
    const v = e?.target?.value ?? '';
    (updateObject as any).target = v ? `index=${v}` : '';
  }

  window.sideAPI.tests.updateStep(testID, commandID, updateObject);
};

export const updateFieldAutoComplete =
  (name: string) =>
  (testID: string, commandID: string) =>
  (_e: any, value: string) => {
    window.sideAPI.tests.updateStep(testID, commandID, {
      [name]: value,
    })
  }
