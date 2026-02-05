function getTokenData() {
    const token = localStorage.getItem("token");

    if(!token) {
        return undefined;
    }

    try {
        const arrayToken = token.split('.');
        const payload = JSON.parse(atob(arrayToken[1]));
        const { estadmin, user_id } = payload;
        return { estadmin, user_id };
    } catch (error) {
        return undefined;
    }
}

function isTokenExpired() {
    const token = localStorage.getItem("token");

    if(!token) {
        return undefined;
    }

    try {
        const arrayToken = token.split('.');
        const payload = JSON.parse(atob(arrayToken[1]));
        return Math.floor(new Date().getTime() / 1000) >= payload.exp;
    } catch (error) {
        return undefined;
    }
}

function isTokenValid() {
    return getTokenData() && !isTokenExpired()
}

async function authenticatedFetch(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            'Authorization': `Bearer ${localStorage.token}`,
            ...options.headers
        }
    });
    return response;
}

function rememberTargetPage() {
    sessionStorage.setItem("redirectAfterLogin", location.href);
}

function redirectAfterLogin() {
    const redirect = sessionStorage.getItem("redirectAfterLogin");
    if (redirect) {
        sessionStorage.removeItem("redirectAfterLogin");
        location.href = redirect;
    } else {
        location.href="../pages/accueil.html"
    }
}