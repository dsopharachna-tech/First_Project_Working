import { createI18n } from "vue-i18n";
import en from "../locales/en.json";
import km from "../locales/km.json";
import ko from "../locales/ko.json";

const STORAGE_KEY = "leave-tracker-locale";
const SUPPORTED_CODES = ["en", "km", "ko"];

const saved =
  typeof localStorage !== "undefined" ? localStorage.getItem(STORAGE_KEY) : null;
const initialLocale = saved && SUPPORTED_CODES.includes(saved) ? saved : "en";

export const i18n = createI18n({
  legacy: false,
  globalInjection: true,
  locale: initialLocale,
  fallbackLocale: "en",
  messages: { en, km, ko },
});

export const SUPPORTED_LOCALES = [
  { value: "en", label: "English" },
  { value: "km", label: "ខ្មែរ" },
  { value: "ko", label: "한국어" },
];

export function setLocale(locale) {
  if (!SUPPORTED_CODES.includes(locale)) return;
  i18n.global.locale.value = locale;
  if (typeof localStorage !== "undefined") {
    localStorage.setItem(STORAGE_KEY, locale);
  }
  if (typeof document !== "undefined") {
    document.documentElement.lang = locale;
  }
}
