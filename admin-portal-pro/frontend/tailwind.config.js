/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            colors: {
                cyber: {
                    yellow: '#FCD12A',
                    green: '#00FF41',
                    red: '#FF3131',
                    black: '#000000',
                    dark: '#111111',
                    border: '#222222',
                }
            },
            fontFamily: {
                orbitron: ['Orbitron', 'sans-serif'],
                rajdhani: ['Rajdhani', 'sans-serif'],
            },
            boxShadow: {
                'neon': '0 0 15px rgba(252, 209, 42, 0.3)',
                'neon-green': '0 0 15px rgba(0, 255, 65, 0.3)',
            }
        },
    },
    plugins: [],
}
