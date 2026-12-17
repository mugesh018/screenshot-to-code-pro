import Editor from '@monaco-editor/react';
export default function CodeEditor({code,onChange,language='html'}){return <Editor height="100%" theme="vs-dark" language={language} value={code} onChange={v=>onChange(v??'')} options={{minimap:{enabled:false},fontSize:13,wordWrap:'on',padding:{top:12}}}/>}
