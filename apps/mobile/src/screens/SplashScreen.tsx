import React, { useEffect, useRef, useState } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  Animated,
  Easing,
  Dimensions,
  Platform,
} from 'react-native';
import LoginScreen from './LoginScreen';

const { width: SCREEN_WIDTH, height: SCREEN_HEIGHT } = Dimensions.get('window');

// Inject true amoeba organic undulation keyframes for Web
const AMOEBA_STYLE_ID = 'bruvoflow-amoeba-opening-style';
if (Platform.OS === 'web' && typeof globalThis !== 'undefined') {
  const doc = (globalThis as any).document;
  if (doc && !doc.getElementById(AMOEBA_STYLE_ID)) {
    const style = doc.createElement('style');
    style.id = AMOEBA_STYLE_ID;
    style.innerHTML = `
      @keyframes amoebaPseudopods {
        0% {
          border-radius: 63% 37% 54% 46% / 55% 48% 52% 45%;
          transform: rotate(0deg);
        }
        25% {
          border-radius: 40% 60% 65% 35% / 40% 65% 35% 60%;
          transform: rotate(45deg);
        }
        50% {
          border-radius: 70% 30% 30% 70% / 60% 30% 70% 40%;
          transform: rotate(90deg);
        }
        75% {
          border-radius: 35% 65% 55% 45% / 45% 55% 45% 55%;
          transform: rotate(135deg);
        }
        100% {
          border-radius: 63% 37% 54% 46% / 55% 48% 52% 45%;
          transform: rotate(180deg);
        }
      }
      .amoeba-organic-portal {
        animation: amoebaPseudopods 4s ease-in-out infinite alternate !important;
      }
    `;
    doc.head.appendChild(style);
  }
}

export default function SplashScreen({ navigation }: any) {
  // 1. Glowing Standalone 'B' (NO BOX)
  const bScale = useRef(new Animated.Value(0.4)).current;
  const bOpacity = useRef(new Animated.Value(0)).current;
  const bGlowPulse = useRef(new Animated.Value(1)).current;
  const bAuraOpacity = useRef(new Animated.Value(0.4)).current;

  // 2. Staggered gliding letters for "RUVOFLOW"
  const letters = ['R', 'U', 'V', 'O', 'F', 'L', 'O', 'W'];
  const letterOpacityAnims = useRef(letters.map(() => new Animated.Value(0))).current;
  const letterTranslateAnims = useRef(letters.map(() => new Animated.Value(-40))).current;
  const brandGroupOpacity = useRef(new Animated.Value(1)).current;

  // Subtitle
  const taglineOpacity = useRef(new Animated.Value(0)).current;
  const taglineTranslateY = useRef(new Animated.Value(16)).current;

  // 3. Amoeba Aperture Opening Animation Values
  // Directly from a single microscopic center point (scale: 0) to full screen (scale: 1)
  const portalScale = useRef(new Animated.Value(0)).current;
  const portalOpacity = useRef(new Animated.Value(0)).current;
  const portalRotate = useRef(new Animated.Value(0)).current;

  // Native dynamic corner radiuses for organic amoeba lobes
  const cornerMorph1 = useRef(new Animated.Value(0)).current;
  const cornerMorph2 = useRef(new Animated.Value(0)).current;

  const [portalActive, setPortalActive] = useState(false);
  const [complete, setComplete] = useState(false);

  useEffect(() => {
    // --- STAGE 1: Pure Black -> Standalone Glowing 'B' ---
    Animated.sequence([
      Animated.delay(600),
      Animated.parallel([
        Animated.timing(bOpacity, {
          toValue: 1,
          duration: 1100,
          easing: Easing.bezier(0.16, 1, 0.3, 1),
          useNativeDriver: false,
        }),
        Animated.spring(bScale, {
          toValue: 1,
          friction: 6,
          tension: 45,
          useNativeDriver: false,
        }),
      ]),
    ]).start(() => {
      Animated.loop(
        Animated.sequence([
          Animated.parallel([
            Animated.timing(bGlowPulse, { toValue: 1.08, duration: 1400, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
            Animated.timing(bAuraOpacity, { toValue: 0.9, duration: 1400, useNativeDriver: false }),
          ]),
          Animated.parallel([
            Animated.timing(bGlowPulse, { toValue: 0.98, duration: 1400, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
            Animated.timing(bAuraOpacity, { toValue: 0.45, duration: 1400, useNativeDriver: false }),
          ]),
        ])
      ).start();
    });

    // --- STAGE 2: Letters Glide (Left -> Right) ---
    const timers: any[] = [];
    letters.forEach((_, idx) => {
      const delay = 1700 + idx * 220;
      const isLast = idx === letters.length - 1;

      const t = setTimeout(() => {
        Animated.parallel([
          Animated.timing(letterOpacityAnims[idx], {
            toValue: 1,
            duration: isLast ? 1100 : 800,
            easing: Easing.bezier(0.25, 0.1, 0.25, 1),
            useNativeDriver: false,
          }),
          Animated.timing(letterTranslateAnims[idx], {
            toValue: 0,
            duration: isLast ? 1200 : 900,
            easing: Easing.bezier(0.16, 1, 0.3, 1),
            useNativeDriver: false,
          }),
        ]).start();
      }, delay);
      timers.push(t);
    });

    // Tagline fade
    const taglineTimer = setTimeout(() => {
      Animated.parallel([
        Animated.timing(taglineOpacity, {
          toValue: 1,
          duration: 900,
          easing: Easing.out(Easing.cubic),
          useNativeDriver: false,
        }),
        Animated.timing(taglineTranslateY, {
          toValue: 0,
          duration: 900,
          easing: Easing.out(Easing.cubic),
          useNativeDriver: false,
        }),
      ]).start();
    }, 4000);

    // --- STAGE 3: THE AMOEBA-SHAPED APERTURE DIRECT OPENING ---
    // NO standalone amoeba graphic or drawing is shown.
    // Instead, right after the logo, a single point in the center opens with the SHAPE of an amoeba,
    // unmasking the LoginScreen directly through its organic morphing silhouette!
    const portalTimer = setTimeout(() => {
      // Fade out the logo as the amoeba opening begins
      Animated.timing(brandGroupOpacity, {
        toValue: 0,
        duration: 600,
        useNativeDriver: false,
      }).start();

      setPortalActive(true);

      // Organic amoeba corner undulation loops
      Animated.loop(
        Animated.sequence([
          Animated.timing(cornerMorph1, { toValue: 1, duration: 900, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
          Animated.timing(cornerMorph1, { toValue: 0, duration: 900, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
        ])
      ).start();

      Animated.loop(
        Animated.sequence([
          Animated.timing(cornerMorph2, { toValue: 1, duration: 750, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
          Animated.timing(cornerMorph2, { toValue: 0, duration: 750, easing: Easing.inOut(Easing.sin), useNativeDriver: false }),
        ])
      ).start();

      Animated.timing(portalRotate, {
        toValue: 1,
        duration: 3200,
        easing: Easing.out(Easing.cubic),
        useNativeDriver: false,
      }).start();

      // Opening blooms directly from single center point (scale: 0) to full screen (scale: 1)
      Animated.parallel([
        Animated.timing(portalOpacity, {
          toValue: 1,
          duration: 400,
          useNativeDriver: false,
        }),
        Animated.timing(portalScale, {
          toValue: 1,
          duration: 2800, // Luxurious, steady, visible organic amoeba expansion
          easing: Easing.bezier(0.22, 1, 0.36, 1),
          useNativeDriver: false,
        }),
      ]).start(() => {
        setComplete(true);
      });
    }, 5500);

    return () => {
      timers.forEach(clearTimeout);
      clearTimeout(taglineTimer);
      clearTimeout(portalTimer);
    };
  }, []);

  // Compute maximum viewport dimension so amoeba aperture engulfs all 4 corners
  const maxDim = Math.ceil(Math.sqrt(SCREEN_WIDTH * SCREEN_WIDTH + SCREEN_HEIGHT * SCREEN_HEIGHT) * 1.6);

  // Dynamic amoeba lobe radiuses
  const rTopLeft = cornerMorph1.interpolate({
    inputRange: [0, 1],
    outputRange: [maxDim * 0.65, maxDim * 0.35],
  });
  const rTopRight = cornerMorph2.interpolate({
    inputRange: [0, 1],
    outputRange: [maxDim * 0.35, maxDim * 0.68],
  });
  const rBottomRight = cornerMorph1.interpolate({
    inputRange: [0, 1],
    outputRange: [maxDim * 0.72, maxDim * 0.40],
  });
  const rBottomLeft = cornerMorph2.interpolate({
    inputRange: [0, 1],
    outputRange: [maxDim * 0.38, maxDim * 0.70],
  });

  const portalRotationDeg = portalRotate.interpolate({
    inputRange: [0, 1],
    outputRange: ['0deg', '90deg'],
  });

  if (complete) {
    return <LoginScreen navigation={navigation} />;
  }

  return (
    <View style={styles.rootContainer}>
      {/* 1. BLACK SPLASH LAYER: Standalone Glowing 'B' & 'RUVOFLOW' */}
      <Animated.View style={[styles.blackLayer, { opacity: brandGroupOpacity }]}>
        <View style={styles.brandCenter}>
          <View style={styles.logoRow}>
            {/* Standalone Glowing Letter 'B' (STRICTLY NO BOX) */}
            <View style={styles.bWrapper}>
              <Animated.View
                style={[
                  styles.bAuraRing,
                  {
                    opacity: bAuraOpacity,
                    transform: [{ scale: bGlowPulse }],
                  },
                ]}
              />

              <Animated.Text
                style={[
                  styles.pureBText,
                  {
                    opacity: bOpacity,
                    transform: [{ scale: Animated.multiply(bScale, bGlowPulse) }],
                  },
                ]}
              >
                B
              </Animated.Text>
            </View>

            {/* "RUVOFLOW" - Left to right staggered glide */}
            <View style={styles.lettersRow}>
              {letters.map((char, i) => {
                const isLast = i === letters.length - 1;
                return (
                  <Animated.Text
                    key={i}
                    style={[
                      styles.letterItem,
                      isLast && styles.lastLetterItem,
                      {
                        opacity: letterOpacityAnims[i],
                        transform: [{ translateX: letterTranslateAnims[i] }],
                      },
                    ]}
                  >
                    {char}
                  </Animated.Text>
                );
              })}
            </View>
          </View>

          {/* Subtitle */}
          <Animated.Text
            style={[
              styles.subtitleText,
              {
                opacity: taglineOpacity,
                transform: [{ translateY: taglineTranslateY }],
              },
            ]}
          >
            Healthcare that understands. Technology that listens.
          </Animated.Text>
        </View>

        {/* Skip button */}
        <Animated.View style={[styles.skipContainer, { opacity: taglineOpacity }]}>
          <TouchableOpacity
            style={styles.skipBtn}
            onPress={() => setComplete(true)}
            activeOpacity={0.7}
          >
            <Text style={styles.skipBtnText}>SKIP INTRO →</Text>
          </TouchableOpacity>
        </Animated.View>
      </Animated.View>

      {/* 2. THE AMOEBA-SHAPED OPENING PORTAL */}
      {/* Expands from a single point (scale: 0) directly into the Light Blue Login Screen */}
      {portalActive && (
        <View style={styles.apertureCenterStage} pointerEvents="box-none">
          <Animated.View
            // @ts-ignore
            className={Platform.OS === 'web' ? 'amoeba-organic-portal' : undefined}
            style={[
              styles.amoebaAperture,
              {
                width: maxDim,
                height: maxDim,
                borderTopLeftRadius: rTopLeft,
                borderTopRightRadius: rTopRight,
                borderBottomRightRadius: rBottomRight,
                borderBottomLeftRadius: rBottomLeft,
                opacity: portalOpacity,
                transform: [
                  { scale: portalScale },
                  { rotate: portalRotationDeg },
                ],
              },
            ]}
          >
            {/* The Light Blue & Crisp White Login Screen revealed THROUGH the amoeba aperture */}
            <View style={styles.unmaskedLoginContent}>
              <LoginScreen navigation={navigation} />
            </View>
          </Animated.View>
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  rootContainer: {
    flex: 1,
    backgroundColor: '#000000',
    overflow: 'hidden',
  },
  blackLayer: {
    ...StyleSheet.absoluteFillObject,
    backgroundColor: '#000000',
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 24,
    zIndex: 10,
  },
  brandCenter: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
  },
  bWrapper: {
    position: 'relative',
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: 6,
  },
  bAuraRing: {
    position: 'absolute',
    width: 90,
    height: 90,
    borderRadius: 45,
    backgroundColor: 'rgba(14, 165, 233, 0.28)',
    ...(Platform.OS === 'web'
      ? { filter: 'blur(18px)' }
      : {
          shadowColor: '#0284C7',
          shadowOffset: { width: 0, height: 0 },
          shadowOpacity: 0.9,
          shadowRadius: 25,
        }),
  },
  pureBText: {
    fontSize: 58,
    fontWeight: '900',
    color: '#38BDF8',
    textShadowColor: 'rgba(14, 165, 233, 1)',
    textShadowOffset: { width: 0, height: 0 },
    textShadowRadius: 32,
    letterSpacing: 1,
    includeFontPadding: false,
  },
  lettersRow: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  letterItem: {
    fontSize: 38,
    fontWeight: '800',
    color: '#E0F2FE',
    letterSpacing: 3,
    textShadowColor: 'rgba(2, 132, 199, 0.8)',
    textShadowOffset: { width: 0, height: 0 },
    textShadowRadius: 20,
    includeFontPadding: false,
  },
  lastLetterItem: {
    color: '#BAE6FD',
    textShadowColor: 'rgba(56, 189, 248, 0.95)',
    textShadowRadius: 24,
  },
  subtitleText: {
    color: '#94A3B8',
    fontSize: 14,
    textAlign: 'center',
    marginTop: 22,
    maxWidth: 320,
    lineHeight: 22,
    letterSpacing: 0.4,
  },
  skipContainer: {
    position: 'absolute',
    bottom: 40,
    alignItems: 'center',
  },
  skipBtn: {
    backgroundColor: 'rgba(15, 23, 42, 0.85)',
    borderColor: 'rgba(56, 189, 248, 0.4)',
    borderWidth: 1,
    paddingVertical: 10,
    paddingHorizontal: 22,
    borderRadius: 999,
  },
  skipBtnText: {
    color: '#38BDF8',
    fontSize: 12,
    fontWeight: '700',
    letterSpacing: 1,
  },

  // -------------------------------------------------------------
  // Amoeba Aperture Styles
  // -------------------------------------------------------------
  apertureCenterStage: {
    ...StyleSheet.absoluteFillObject,
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 20,
  },
  amoebaAperture: {
    backgroundColor: '#F0F6FC', // Clinical light-blue portal opening
    overflow: 'hidden',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 4,
    borderColor: '#38BDF8', // Glowing cyan edge of the opening
    ...(Platform.OS === 'web'
      ? {
          boxShadow: '0 0 50px rgba(56, 189, 248, 0.7), inset 0 0 40px rgba(2, 132, 199, 0.25)',
        }
      : {
          shadowColor: '#38BDF8',
          shadowOffset: { width: 0, height: 0 },
          shadowOpacity: 0.9,
          shadowRadius: 35,
          elevation: 25,
        }),
  },
  unmaskedLoginContent: {
    width: SCREEN_WIDTH,
    height: SCREEN_HEIGHT,
    backgroundColor: '#F0F6FC',
  },
});
