import { TargetAndTransition, Transition } from 'framer-motion';

export const springSmooth: Transition = {
  type: 'spring',
  stiffness: 400,
  damping: 30,
};

export const springBouncy: Transition = {
  type: 'spring',
  stiffness: 500,
  damping: 25,
};

export const morphTransition: Transition = {
  type: 'spring',
  stiffness: 350,
  damping: 28,
};

export const fadeInScale = {
  initial: { opacity: 0, scale: 0.95 },
  animate: { opacity: 1, scale: 1 },
  exit: { opacity: 0, scale: 0.95 },
  transition: springSmooth,
};

export const slideUpFade = {
  initial: { opacity: 0, y: 15 },
  animate: { opacity: 1, y: 0 },
  exit: { opacity: 0, y: -15 },
  transition: { duration: 0.25, ease: 'easeOut' },
};

export const staggerContainer = {
  animate: {
    transition: {
      staggerChildren: 0.06,
    },
  },
};
