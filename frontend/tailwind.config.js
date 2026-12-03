/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // Deloitte-inspired palette
        brand: {
          green: '#86BC25',
          'green-deep': '#046A38',
        },
        surface: {
          white: '#FFFFFF',
          offwhite: '#F7F8F6',
        },
        border: {
          light: '#D0D0CE',
        },
        text: {
          primary: '#000000',
          secondary: '#53565A',
          muted: '#75787B',
        },
        accent: {
          blue: '#0076A8',
        },
        // Semantic colors
        success: {
          light: '#E8F5E9',
          DEFAULT: '#2E7D32',
          dark: '#1B5E20',
        },
        warning: {
          light: '#FFF8E1',
          DEFAULT: '#F57F17',
          dark: '#F9A825',
        },
        error: {
          light: '#FFEBEE',
          DEFAULT: '#C62828',
          dark: '#B71C1C',
        },
        info: {
          light: '#E3F2FD',
          DEFAULT: '#1565C0',
          dark: '#0D47A1',
        },
      },
      borderRadius: {
        sm: '6px',
        md: '10px',
        lg: '12px',
      },
      boxShadow: {
        card: '0 2px 8px rgba(0, 0, 0, 0.05)',
        'card-hover': '0 4px 16px rgba(0, 0, 0, 0.08)',
      },
      fontFamily: {
        sans: ['Open Sans', 'Arial', 'Helvetica', 'sans-serif'],
      },
      fontSize: {
        'page-heading': ['2.25rem', { lineHeight: '1.2', fontWeight: '600' }], // 36px
        'section-heading': ['1.5rem', { lineHeight: '1.3', fontWeight: '600' }], // 24px
        'card-heading': ['1.125rem', { lineHeight: '1.4', fontWeight: '600' }], // 18px
        'body': ['1rem', { lineHeight: '1.5', fontWeight: '400' }], // 16px
        'body-sm': ['0.875rem', { lineHeight: '1.5', fontWeight: '400' }], // 14px
        'helper': ['0.75rem', { lineHeight: '1.5', fontWeight: '400' }], // 12px
      },
      spacing: {
        '18': '4.5rem', // 72px
      },
    },
  },
  plugins: [],
}