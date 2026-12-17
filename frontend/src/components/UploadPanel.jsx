import { useState } from 'react';
import { Upload, ScanLine } from 'lucide-react';

export default function UploadPanel({ onGenerate, busy }) {
  const [file, setFile] = useState(null);
  const [name, setName] = useState('Screenshot Project');

  // Gemini is the only AI provider used by the application.
  const provider = 'GEMINI';

  return (
    <div className="glass rounded-2xl p-5 space-y-4">

      {/* Screenshot upload area */}
      <div className="capture-frame rounded-xl p-8 text-center border border-dashed border-white/15">

        <Upload className="mx-auto mb-3 text-amber" />

        <p className="font-medium">
          Drop a screenshot here
        </p>

        <p className="text-sm text-white/45 mt-1">
          PNG, JPG or WebP · max 5 MB
        </p>

        <input
          className="mt-4 w-full text-sm"
          type="file"
          accept="image/png,image/jpeg,image/webp"
          onChange={(e) => {
            setFile(e.target.files?.[0] || null);
          }}
        />

      </div>

      {/* Project name */}
      <input
        className="w-full rounded-lg bg-white/5 border border-white/10 p-3 outline-none"
        value={name}
        onChange={(e) => setName(e.target.value)}
        placeholder="Project name"
      />

      {/* AI Provider */}
      <div
        className="w-full rounded-lg bg-white/5 border border-white/10 p-3 text-white"
      >
        GEMINI
      </div>

      {/* Generate button */}
      <button
        disabled={!file || busy}
        onClick={() => onGenerate(file, provider, name)}
        className="w-full rounded-lg bg-amber text-ink font-semibold p-3 disabled:opacity-40 flex justify-center gap-2"
      >
        <ScanLine size={18} />

        {busy ? 'Generating…' : 'Generate code'}
      </button>

    </div>
  );
}