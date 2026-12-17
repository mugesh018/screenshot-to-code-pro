
import { useEffect, useState } from 'react';
import {
    LogOut,
    Download,
    Trash2,
    Sparkles,
    PanelRightOpen
} from 'lucide-react';

import UploadPanel from '../components/UploadPanel';
import CodeEditor from '../components/Editor';
import Preview from '../components/Preview';

import {
    downloadZip,
    generate,
    projects,
    removeProject,
    updateProject
} from '../lib/api';

export default function Dashboard({ user, onLogout }) {
    const [items, setItems] = useState([]);
    const [selected, setSelected] = useState(null);
    const [busy, setBusy] = useState(false);
    const [tab, setTab] = useState('html');
    const [error, setError] = useState('');
    const [downloading, setDownloading] = useState(false);

    async function load() {
        try {
            setItems(await projects());
        } catch (e) {
            setError('Could not load projects.');
        }
    }

    useEffect(() => {
        load();
    }, []);

    async function create(file, provider, name) {
        setBusy(true);
        setError('');

        try {
            const p = await generate(file, provider, name);
            setSelected(p);
            await load();
        } catch (e) {
            setError(
                e.response?.data?.message || 'Generation failed.'
            );
        } finally {
            setBusy(false);
        }
    }

    async function save() {
        if (!selected) return;

        try {
            const p = await updateProject(selected.id, {
                name: selected.name,
                html: selected.html,
                css: selected.css,
                javascript: selected.javascript
            });

            setSelected(p);
            await load();
        } catch (e) {
            setError(
                e.response?.data?.message || 'Could not save project.'
            );
        }
    }

    async function handleDownload() {
        if (!selected || downloading) return;

        setDownloading(true);
        setError('');

        try {
            await downloadZip(selected.id);
        } catch (e) {
            setError(
                e.response?.data?.message ||
                'ZIP download failed. Please try again.'
            );
        } finally {
            setDownloading(false);
        }
    }

    async function remove(id) {
        try {
            await removeProject(id);

            if (selected?.id === id) {
                setSelected(null);
            }

            await load();
        } catch (e) {
            setError(
                e.response?.data?.message ||
                'Could not delete project.'
            );
        }
    }

    const update = (key, value) => {
        setSelected(s => ({ ...s, [key]: value }));
    };

    return (
        <main className="min-h-screen bg-ink">
            <header className="h-16 border-b border-white/10 flex items-center px-5 gap-5">
                <div className="font-bold">
                    S2C<span className="text-amber">.</span>
                </div>

                <div className="text-sm text-white/45">
                    Screenshot → Code
                </div>

                <div className="ml-auto flex items-center gap-4 text-sm">
                    <span className="text-white/55">{user.name}</span>

                    <button onClick={onLogout}>
                        <LogOut size={17} />
                    </button>
                </div>
            </header>

            <div className="grid lg:grid-cols-[300px_1fr] min-h-[calc(100vh-64px)]">
                <aside className="border-r border-white/10 p-4 space-y-5">
                    <UploadPanel onGenerate={create} busy={busy} />

                    <div>
                        <div className="flex items-center justify-between mb-2">
                            <h2 className="text-xs uppercase tracking-widest text-white/35">
                                Projects
                            </h2>

                            <span className="text-xs text-white/35">
                                {items.length}
                            </span>
                        </div>

                        {items.map(p => (
                            <div
                                key={p.id}
                                className="w-full rounded-lg hover:bg-white/5 mb-1 flex items-center gap-2"
                            >
                                <button
                                    onClick={() => setSelected(p)}
                                    className="text-left p-3 truncate text-sm flex-1"
                                >
                                    {p.name}
                                </button>

                                <button
                                    onClick={() => remove(p.id)}
                                    aria-label={`Delete ${p.name}`}
                                    className="p-2 text-white/25 hover:text-red-300"
                                >
                                    <Trash2 size={14} />
                                </button>
                            </div>
                        ))}
                    </div>
                </aside>

                <section className="min-w-0 flex flex-col">
                    {error && (
                        <div className="m-4 p-3 rounded-lg bg-red-400/10 text-red-200 text-sm">
                            {error}
                        </div>
                    )}

                    {!selected ? (
                        <div className="flex-1 grid place-items-center p-10 text-center">
                            <div>
                                <Sparkles
                                    className="mx-auto text-amber mb-5"
                                    size={34}
                                />

                                <h1 className="text-4xl font-bold mb-3">
                                    Turn pixels into code.
                                </h1>

                                <p className="text-white/45 max-w-lg">
                                    Upload a UI screenshot to generate a
                                    responsive implementation, then edit it
                                    and see the result live.
                                </p>
                            </div>
                        </div>
                    ) : (
                        <>
                            <div className="h-12 border-b border-white/10 flex items-center px-4 gap-1">
                                <button
                                    onClick={() => setTab('html')}
                                    className={`px-3 py-2 text-xs rounded ${
                                        tab === 'html' ? 'bg-white/10' : ''
                                    }`}
                                >
                                    HTML
                                </button>

                                <button
                                    onClick={() => setTab('css')}
                                    className={`px-3 py-2 text-xs rounded ${
                                        tab === 'css' ? 'bg-white/10' : ''
                                    }`}
                                >
                                    CSS
                                </button>

                                <button
                                    onClick={() => setTab('javascript')}
                                    className={`px-3 py-2 text-xs rounded ${
                                        tab === 'javascript' ? 'bg-white/10' : ''
                                    }`}
                                >
                                    JS
                                </button>

                                <div className="ml-auto flex gap-2">
                                    <button
                                        onClick={save}
                                        className="text-xs rounded bg-teal px-3 py-2 text-ink font-semibold"
                                    >
                                        Save
                                    </button>

                                    <button
                                        onClick={handleDownload}
                                        disabled={downloading}
                                        className="text-xs rounded bg-white/10 px-3 py-2 flex items-center gap-2 disabled:opacity-50"
                                    >
                                        <Download size={14} />

                                        {downloading ? 'Downloading...' : 'ZIP'}
                                    </button>

                                    <span className="text-xs text-white/35 flex items-center gap-1">
                                        <PanelRightOpen size={14} />
                                        Live
                                    </span>
                                </div>
                            </div>

                            <div className="grid xl:grid-cols-2 min-h-0 flex-1">
                                <div className="min-h-[55vh] border-r border-white/10">
                                    <CodeEditor
                                        language={
                                            tab === 'javascript'
                                                ? 'javascript'
                                                : tab
                                        }
                                        code={selected[tab]}
                                        onChange={v => update(tab, v)}
                                    />
                                </div>

                                <div className="min-h-[55vh] bg-white">
                                    <Preview
                                        html={selected.html}
                                        css={selected.css}
                                        javascript={selected.javascript}
                                    />
                                </div>
                            </div>
                        </>
                    )}
                </section>
            </div>
        </main>
    );
}
