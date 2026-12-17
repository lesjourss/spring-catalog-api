const LOGIN_URL = 'http://localhost:8081/api/auth/login';
const loginForm = document.getElementById('loginForm');
const loginButton = document.getElementById('loginButton');
const errorAlert = document.getElementById('errorAlert');

loginForm.addEventListener('submit', async event => {
    event.preventDefault();
    errorAlert.classList.add('d-none');
    loginButton.disabled = true;

    try {
        const response = await fetch(LOGIN_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: document.getElementById('username').value.trim(),
                password: document.getElementById('password').value
            })
        });
        if (!response.ok) {
            throw new Error(response.status === 401
                ? 'Username atau password salah.'
                : `Login gagal (HTTP ${response.status}).`);
        }
        const data = await response.json();
        if (typeof data.token !== 'string' || !data.token.trim()) {
            throw new Error('Respons login tidak memiliki token yang valid.');
        }
        localStorage.setItem('jwtToken', data.token);
        window.location.replace('index.html');
    } catch (error) {
        errorAlert.textContent = error instanceof TypeError
            ? 'Backend tidak dapat dihubungi. Periksa koneksi dan coba lagi.'
            : error.message;
        errorAlert.classList.remove('d-none');
    } finally {
        loginButton.disabled = false;
    }
});
