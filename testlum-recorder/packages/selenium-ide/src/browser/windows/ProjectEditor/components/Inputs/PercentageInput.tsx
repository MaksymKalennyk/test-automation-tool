import React, { ChangeEvent, useState } from 'react';
import TextField from '@mui/material/TextField';

interface PercentageInputProps {
  value: string;
  onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  disabled?: boolean;
  label: string;
}

const PercentageInput: React.FC<PercentageInputProps> = ({
                                                           value,
                                                           onChange,
                                                           disabled = false,
                                                           label,
                                                         }) => {
  const [error, setError] = useState("");

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const inputValue = event.target.value;

    // Allow empty input for clearing the field
    if (inputValue === "") {
      setError("");
      onChange(event);
      return;
    }

    // Validate integer percentage (0-100) without leading zeros
    if (/^(100|[1-9]?[0-9])$/.test(inputValue)) {
      setError("");
      onChange(event);
    } else {
      setError("Enter a percentage from 0 to 100 without leading zeros.");
    }
  };

  return (
    <TextField
      id="percentageInput"
      label={label}
      name="percentageInput"
      size="small"
      type="text"
      value={value}
      onChange={handleChange}
      disabled={disabled}
      error={!!error}
      helperText={error || "Enter a percentage from 0 to 100."}
      inputProps={{
        inputMode: 'numeric',
        pattern: '^(100|[1-9]?[0-9])$',
        style: { appearance: 'textfield' },
      }}
    />
  );
};

export default PercentageInput;