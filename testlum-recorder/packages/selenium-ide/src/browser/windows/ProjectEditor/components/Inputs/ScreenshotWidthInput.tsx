import React, { ChangeEvent } from "react";
import TextField from "@mui/material/TextField";

interface ScreenshotWidthInputProps {
  value: string;
  onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  disabled?: boolean;
}

const ScreenshotWidthInput: React.FC<ScreenshotWidthInputProps> = ({
                                                                   value,
                                                                   onChange,
                                                                   disabled = false,
                                                                 }) => {
  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    let inputValue = event.target.value;

    if (!/^\d*$/.test(inputValue)) {
      return;
    }

    if (inputValue.startsWith("0")) {
      return;
    }

    onChange(event);
  };

  return (
    <TextField
      id="screenshotWidthInput"
      label="Screenshots width"
      name="screenshotWidthInput"
      size="small"
      type="text"
      value={value}
      onChange={handleChange}
      disabled={disabled}
      inputProps={{
        inputMode: "numeric",
        pattern: "[1-9][0-9]*",
        style: { appearance: "textfield" },
      }}
    />
  );
};

export default ScreenshotWidthInput;