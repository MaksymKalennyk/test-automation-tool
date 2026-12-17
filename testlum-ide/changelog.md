22.01.2025 
- Added new AI integration in the Project Creation Wizard. With this setup it is possible to use new AI Command from the UI Editor Palette. 
- On project startup IDE reads all scenarios and collect all locators which are currently used in scenarios. Based on that it writes data 
to locatorStore.xml file in IDE directory and then handle changes in scenarios to update this file.
22.01.2025 
- New date command added for dynamic time management. Simplify your test data setup by generating precise timestamps or relative dates (future/past) on the fly.
- Full support for custom formatting and timezones ensures compatibility with any data standard.
- Also added a visual date picker to the editor for quick selection of constant values.