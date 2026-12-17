import React, { FC, useState } from 'react';
import FormControl from '@mui/material/FormControl';
import Stack from '@mui/material/Stack';
import TextField from 'browser/components/UncontrolledTextField';
import { TestShape } from "@seleniumhq/side-api";

export interface TestSettingsProps {
  test: TestShape
}

export interface MiniProjectShape {
  id: string
  name: string
}

const {
  plugins: { },
  tests: { rename, update },
} = window.sideAPI

const TestSettings: FC<TestSettingsProps> = ({ test }) => {
  const [isVariationsValueValid, setIsVariationsValueValid] = useState(true);

  const handleVariationsChange = (e: any) => {
    const value = e.target.value;
    if (value === '') {
      setIsVariationsValueValid(true);
      update(test.id, value, "variations");
    } else {
      let isValid = value.endsWith('.csv') && !value.startsWith('.');
      setIsVariationsValueValid(isValid);
      if (isValid) {
        update(test.id, value, "variations");
      }
    }
  };

  return (
    <>
      <Stack className="p-4" spacing={1} key={test.id}>
        <FormControl>
          <TextField
            id="name"
            label="Name"
            name="name"
            onBlur={(e: any) => {
              rename(test.id, e.target.value,)
            }}
            size="small"
            value={test?.name}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="path"
            label="Test path"
            name="path"
            size="small"
            value={test?.filePath}
            InputProps={{ readOnly: true }}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="description"
            label="Test description"
            name="description"
            onBlur={(e: any) => {
              update(test.id, e.target.value, "description")
            }}
            size="small"
            value={test?.description ?? ''}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="variations"
            label="Variations"
            name="variations"
            onBlur={handleVariationsChange}
            size="small"
            value={test?.variations ?? ''}
            error={!isVariationsValueValid}
            helperText={!isVariationsValueValid ? "File must end with .csv" : ""}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="tags"
            label="Test tag"
            name="tags"
            onBlur={(e: any) => {
              update(test.id, e.target.value, "scenarioTags")
            }}
            size="small"
            value={test?.scenarioTags ?? ''}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="jira"
            label="Test jira"
            name="jira"
            onBlur={(e: any) => {
              update(test.id, e.target.value, "jira")
            }}
            size="small"
            value={test?.jira ?? ''}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="developer"
            label="Test developer"
            name="developer"
            onBlur={(e: any) => {
              update(test.id, e.target.value, "developer")
            }}
            size="small"
            value={test?.developer ?? ''}
          />
        </FormControl>
        <FormControl>
          <TextField
            id="link"
            label="Test link"
            name="link"
            onBlur={(e: any) => {
              update(test.id, e.target.value, "link")
            }}
            size="small"
            value={test?.link ?? ''}
          />
        </FormControl>
      </Stack>
    </>
  );
}

export default TestSettings;
