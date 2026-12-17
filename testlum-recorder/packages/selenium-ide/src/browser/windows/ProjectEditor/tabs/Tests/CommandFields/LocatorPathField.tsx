import HelpCenter from '@mui/icons-material/HelpCenter'
import Autocomplete from '@mui/material/Autocomplete'
import FormControl from '@mui/material/FormControl'
import TextField from '@mui/material/TextField'
import Tooltip from '@mui/material/Tooltip'
import React, {FC, useEffect} from 'react'
import { updateFieldAutoComplete } from './utils'
import { CommandArgFieldProps } from '../types'
import {LocatorShape} from "@seleniumhq/side-model";
import startCase from "lodash/fp/startCase";

const locatorFileOptionsCache = new Set<string>()

const CommandLocatorPathField: FC<CommandArgFieldProps> = ({
                                                               command,
                                                               commands,
                                                               fieldName,
                                                               testID,
                                                           }) => {
    const FieldName = startCase(fieldName)
    const fullnote = commands[command.command][fieldName]?.description ?? ''
    const label = FieldName

  const updateTargetAutoComplete = updateFieldAutoComplete(fieldName)
  const [localValue, setLocalValue] = React.useState(command.locatorFile)
  const [pathError, setPathError] = React.useState(false)
  const [options, setOptions] = React.useState(
    Array.from(locatorFileOptionsCache)
  )
  const isPasteOrHighlight = ['paste', 'highlight'].includes(command.command)
  const locatorStrategyAttr = command.attributes?.find(
    (a: any) => a.name === 'locatorStrategy'
  )
  const locatorStrategy = (locatorStrategyAttr?.value ?? '').trim()
  const usingNonLocatorIdStrategy =
    locatorStrategy !== '' && locatorStrategy !== 'locatorId'
  const shouldSkipEmptyError = isPasteOrHighlight && !localValue
  const shouldDisableLocatorFileValidation =
    usingNonLocatorIdStrategy && !localValue
  const showError =
    !shouldSkipEmptyError && !shouldDisableLocatorFileValidation && pathError

    const handlePathChange = (e: any) => {
        setLocalValue(e);
        const regexString = "(^[\\\\\\/][^\\\\\\/]+[\\\\\\/]locators(?:[\\\\\\/][^\\\\\\/]+)*[\\\\\\/]?\\.xml$)|(^default\\.xml$)";
        const regExp = new RegExp(regexString)
        if (regExp.test(e)) {
            setPathError(false);
        } else {
            setPathError(true);
        }
    }

    const parseLocators = async () => {
        // if (process.env.JWT_TOKEN != null) {
        //     if (process.env.JWT_TOKEN !== '' && process.env.JWT_TOKEN !== 'placeholder') {
                try {
                    const response = await fetch('http://localhost:50000/locator/locators', {
                        method: 'GET',
                        headers: {
                            'Content-Type': 'application/json',
                            // 'Authorization': 'Bearer ' + process.env.JWT_TOKEN,
                        },
                    })
                    const locatorResponse = await response.json()
                    console.log(JSON.stringify(locatorResponse))
                    const locators: LocatorShape[] = locatorResponse.map((locator: any) => {
                        return locator as LocatorShape
                    })
                    const paths: string[] = locators
                      .map(locator => locator.locatorFile)
                      .filter(Boolean)
                    const uniquePaths = Array.from(
                      new Set([...Array.from(locatorFileOptionsCache), ...paths])
                    )
                    uniquePaths.forEach((path) => locatorFileOptionsCache.add(path))
                    setOptions(uniquePaths)
                } catch (error) {
                    console.error(error)
                }
            }
    //     }
    // }

    useEffect(() => {
        handlePathChange(command.locatorFile)
        setOptions(Array.from(locatorFileOptionsCache))
        parseLocators()
    }, [command.id])

    return (
        <FormControl className="flex flex-row" sx={{ bottom: '8px', height: '52px', top: '4px'}}>
            <Autocomplete
                className="flex-1"
                inputValue={localValue}
                componentsProps={{
                    paper: {
                        sx: {
                            zIndex: 3000,
                        },
                    },
                }}
                onChange={(_event: any, newValue: string | null) => {
                  setLocalValue(newValue ?? '');
                  handlePathChange(newValue ?? '');
                }}
                onInputChange={(_event, newInputValue) => {
                  setLocalValue(newInputValue ?? '');
                  handlePathChange(newInputValue ?? '');
                }}
                onOpen={() => parseLocators()}
                onContextMenu={() => {
                    window.sideAPI.menus.open('textField')
                }}
                options={options}
                renderInput={(params) => (
                    <TextField
                        {...params}
                        inputProps={{
                            ...params.inputProps,
                            ['data-overridearrowkeys']: true,
                        }}
                        onBlur={(event) => {
                          updateTargetAutoComplete(testID, command.id)(event, localValue ?? '');
                          const trimmed = (localValue ?? '').trim()
                          if (trimmed && !locatorFileOptionsCache.has(trimmed)) {
                            locatorFileOptionsCache.add(trimmed)
                            setOptions(Array.from(locatorFileOptionsCache))
                          }
                        }}
                        onFocus={() => parseLocators()}
                        error={showError}
                        label={label}
                        name={fieldName}
                    />
                )}
                renderOption={(props, option) => (
                    <li
                        {...props}
                        style={{
                            overflowX: "auto",
                            whiteSpace: "nowrap",
                            maxWidth: "100%",
                        }}
                    >
                        {option}
                    </li>
                )}
                size="small"
                text-overflow="ellipsis"
                overflow-x="auto"
                white-space="nowrap"
                value={localValue}
            />
            <Tooltip className="mx-2 my-auto" title={fullnote} placement="top-end">
                <HelpCenter />
            </Tooltip>
        </FormControl>
    )
}

export default CommandLocatorPathField
