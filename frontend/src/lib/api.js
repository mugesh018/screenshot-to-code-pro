
import axios from 'axios';

export const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
});

// Attach JWT token to every API request
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('s2c_token');

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// Login
export async function login(email, password) {
    const { data } = await api.post('/auth/login', {
        email,
        password
    });

    return data;
}

// Register
export async function register(name, email, password) {
    const { data } = await api.post('/auth/register', {
        name,
        email,
        password
    });

    return data;
}

// Generate code from screenshot
export async function generate(screenshot, provider, projectName) {
    const form = new FormData();

    form.append('screenshot', screenshot);

    if (provider) {
        form.append('provider', provider);
    }

    if (projectName) {
        form.append('projectName', projectName);
    }

    const { data } = await api.post('/generate', form);

    return data;
}

// Get all projects
export async function projects() {
    const { data } = await api.get('/projects');

    return data;
}

// Delete project
export async function removeProject(id) {
    await api.delete(`/projects/${id}`);
}

// Download project as ZIP
export async function downloadZip(id) {
    const response = await api.get(`/projects/${id}/download`, {
        responseType: 'blob'
    });

    const blob = new Blob([response.data], {
        type: 'application/zip'
    });

    const url = window.URL.createObjectURL(blob);

    const link = document.createElement('a');
    link.href = url;
    link.download = 'screenshot-project.zip';

    document.body.appendChild(link);
    link.click();
    link.remove();

    window.URL.revokeObjectURL(url);
}

// Update project
export async function updateProject(id, payload) {
    const { data } = await api.put(`/projects/${id}`, payload);

    return data;
}
