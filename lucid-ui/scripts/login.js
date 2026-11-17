console.log('login.js file loaded');

redirectIfAlreadyLoggedIn();

document.getElementById('login_form').addEventListener('submit', async (e) => {
    console.log('Login form submitted');
    e.preventDefault();
    const username = document.getElementById('user_name').value;
    const password = document.getElementById('pass_word').value;
    console.log('Login attempt:', username, password);

    try {
        const body = new URLSearchParams({
            username,
            password,
        });

        const response = await fetch('http://localhost:8080/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: body.toString(),
        });

        const responseText = await response.text();
        let payload = null;

        try {
            payload = responseText ? JSON.parse(responseText) : null;
            console.log(payload)
        } catch (error) {
            payload = null;
        }

        const token = payload && payload.jwt_token ? payload.jwt_token : null;

        if (response.ok && token) {
            saveAuth(username, token);
            window.location.href = '../pages/home.html';
        } else {
            const errorMessage = payload && payload.message
                ? payload.message
                : (payload && payload.error ? payload.error : responseText || 'Login failed');
            alert(errorMessage || 'Login failed');
        }
    } catch (error) {
        console.error('Error during login:', error);
        alert('An error occurred during login. Please try again later.');
    }
});