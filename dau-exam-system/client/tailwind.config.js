/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        dau: {
          navy: '#0F2752',
          blue: '#1E60D5',
          lightBlue: '#3B82F6',
          orange: '#FF6B00',
          amber: '#F59E0B',
          emerald: '#10B981',
          slate: '#0B1528',
          card: '#FFFFFF',
          bg: '#F8FAFC',
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
      boxShadow: {
        'glow-blue': '0 0 25px -5px rgba(30, 96, 213, 0.4)',
        'glow-orange': '0 0 25px -5px rgba(255, 107, 0, 0.4)',
        'morph': '0 10px 30px -10px rgba(15, 39, 82, 0.15)',
      },
      animation: {
        'pulse-slow': 'pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite',
        'float': 'float 4s ease-in-out infinite',
      },
      keyframes: {
        float: {
          '0%, 100%': { transform: 'translateY(0px)' },
          '50%': { transform: 'translateY(-6px)' },
        }
      }
    },
  },
  plugins: [],
}
