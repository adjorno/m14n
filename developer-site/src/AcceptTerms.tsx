import { useState } from "react";
import { Button, Link } from "zudoku/components";
import { Checkbox } from "zudoku/ui/Checkbox";

export const AcceptTerms = ({ disabled, onAccept }: { disabled: boolean; onAccept: () => void }) => {
  const [checked, setChecked] = useState(false);
  return (
    <div className="flex flex-col items-start gap-4 rounded-xl border bg-card p-4">
      <div className="flex items-start gap-3">
        <Checkbox id="terms" className="mt-1 border-primary" checked={checked} onCheckedChange={(it) => setChecked(it === true)} />
        <label htmlFor="terms">
          I accept the{" "}
          <Link to="/terms" target="_blank" className="underline">terms and conditions</Link> and have read the{" "}
          <Link to="/privacy" target="_blank" className="underline">privacy notice</Link>.
        </label>
      </div>
      <Button disabled={disabled || !checked} onClick={onAccept}>Continue</Button>
    </div>
  );
};
