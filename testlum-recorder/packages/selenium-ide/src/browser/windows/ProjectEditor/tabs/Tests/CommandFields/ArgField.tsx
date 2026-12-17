import { ArgNames } from "@seleniumhq/side-model/src/ArgTypes";
import React, { FC } from "react";
import CommandLocatorField from "./LocatorField";
import CommandTextField from "./TextField";
import { CommandArgFieldProps } from "../types";
import CommandLocatorPathField from "browser/windows/ProjectEditor/tabs/Tests/CommandFields/LocatorPathField";

const ArgField: FC<CommandArgFieldProps> = (props) => {
  const {
    commands,
    command,
    fieldName
  } = props;
  const commandName = command.command;
  const scrollType =
    command.attributes?.find((a) => a.name === 'type')?.value ?? 'inner'
  const isScrollLocatorField =
    fieldName === 'locator' ||
    fieldName === 'locatorId' ||
    fieldName === 'locatorFile' ||
    fieldName === 'locatorStrategy'

  if (commandName === 'scroll' && isScrollLocatorField && scrollType !== 'inner') {
    return null
  }

  const arg = commands[commandName][fieldName]?.name as ArgNames;
  if (fieldName === 'index' && commandName === 'switchToFrame') {
    return <CommandTextField {...props} />;
  }
  switch (arg) {
    case 'alert text':
    case 'conditional expression':
    case 'json':
    case 'loop limit':
    case 'message':
    case 'script':
    case 'test case':
    case 'text':
    case 'times':
    case 'url':
    case 'value':
    case 'variable name':
    case 'wait time':
    case 'window handle':
    case 'xpath':
    case 'boolean':
    case 'locator strategy':
    case 'click method':
    case 'attribute name':
    case 'select type':
    case 'select by':
    case 'wait unit':
    case 'scroll type':
    case 'scroll direction':
    case 'scroll measure':
    case 'file':
    case 'percentage':
    case 'navigate commands':
    case 'tab index':
    case 'db type':
    case 'alias':
    case 'length':
    case 'condition name':
    case 'variations':
    case 'scenario':
    case 'api alias':
    case 'credentials':
    case 'login endpoint':
    case 'endpoint':
    case 'code':
    case 'header name':
    case 'data':
    case 'param':
    case 'content type':
    case 'storage name':
    case 'routing key':
    case 'action':
    case 'timeout':
    case 'exchange':
    case 'correlation id':
    case 'queue':
    case 'prefetch count':
    case 'timeout millis':
    case 'bucket':
    case 'key':
    case 'delay seconds':
    case 'message deduplication id':
    case 'message group id':
    case 'max number of messages':
    case 'visibility timeout':
    case 'receive request attempt id':
    case 'warning name':
    case 'function name':
    case 'charset':
    case 'comment':
    case 'topic':
    case 'limit':
    case "format":
    case "timezone":
    case "unit":
    case 'recipient email':
    case 'locatorId':
    case 'swipe direction':
    case 'swipe type':
    case 'condition':
    case 'threshold':
    case 'destination phone number':
    case 'ai name':
    case 'prompt':
      return <CommandTextField {...props} />
    case 'locator file':
      return <CommandLocatorPathField {...props} />
    case 'attribute locator':
    case 'form locator':
    case 'locator':
    case 'index':
    case 'locator of drag destination object':
    case 'locator of object to be dragged':
    case 'select locator':
      return (
        <CommandLocatorField {...props} key={JSON.stringify(props.command)} />
      )
    default:
      return null
  }
};

export default ArgField;
