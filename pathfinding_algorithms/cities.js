const cities = {
    "1": {
      "id": 1,
      "name": "Argelac",
      "latitude": 47.926956,
      "longitude": -4.569858
    },
    "2": {
      "id": 2,
      "name": "Beauvigne",
      "latitude": 44.720258,
      "longitude": -1.953618
    },
    "3": {
      "id": 3,
      "name": "Cantaloux",
      "latitude": 48.780947,
      "longitude": 4.032433
    },
    "4": {
      "id": 4,
      "name": "Dornay",
      "latitude": 50.15118,
      "longitude": -3.752407
    },
    "5": {
      "id": 5,
      "name": "Evrieux",
      "latitude": 46.012912,
      "longitude": -4.506677
    },
    "6": {
      "id": 6,
      "name": "Fauconville",
      "latitude": 44.224014,
      "longitude": 1.77069
    },
    "7": {
      "id": 7,
      "name": "Givry-sur-Mer",
      "latitude": 42.533517,
      "longitude": -2.275343
    },
    "8": {
      "id": 8,
      "name": "Hauteciel",
      "latitude": 48.018983,
      "longitude": 2.293228
    },
    "9": {
      "id": 9,
      "name": "Islefort",
      "latitude": 44.239877,
      "longitude": 2.878307
    },
    "10": {
      "id": 10,
      "name": "Jarnacq",
      "latitude": 49.422988,
      "longitude": -4.814216
    },
    "11": {
      "id": 11,
      "name": "Keravel",
      "latitude": 49.391209,
      "longitude": 4.31544
    },
    "12": {
      "id": 12,
      "name": "Lacordière",
      "latitude": 45.294205,
      "longitude": -2.847671
    },
    "13": {
      "id": 13,
      "name": "Montelieu",
      "latitude": 50.723475,
      "longitude": -0.456952
    },
    "14": {
      "id": 14,
      "name": "Novacelles",
      "latitude": 43.116163,
      "longitude": -3.623344
    },
    "15": {
      "id": 15,
      "name": "Ormeval",
      "latitude": 49.75795,
      "longitude": 3.069184
    },
    "16": {
      "id": 16,
      "name": "Pleinecourt",
      "latitude": 49.402729,
      "longitude": 4.73246
    },
    "17": {
      "id": 17,
      "name": "Querviannes",
      "latitude": 47.018807,
      "longitude": 7.945128
    },
    "18": {
      "id": 18,
      "name": "Rocheval",
      "latitude": 45.631103,
      "longitude": 2.386936
    },
    "19": {
      "id": 19,
      "name": "Saint-Arvel",
      "latitude": 49.598761,
      "longitude": 3.264461
    },
    "20": {
      "id": 20,
      "name": "Trévigne",
      "latitude": 49.883021,
      "longitude": 2.721048
    },
    "21": {
      "id": 21,
      "name": "Ussonnière",
      "latitude": 48.500232,
      "longitude": -4.295118
    },
    "22": {
      "id": 22,
      "name": "Valmonts",
      "latitude": 44.305505,
      "longitude": -1.080079
    },
    "23": {
      "id": 23,
      "name": "Wissac",
      "latitude": 43.002169,
      "longitude": -1.82716
    },
    "24": {
      "id": 24,
      "name": "Yvernas",
      "latitude": 43.188813,
      "longitude": -1.230748
    },
    "25": {
      "id": 25,
      "name": "Zelac",
      "latitude": 47.894023,
      "longitude": -0.084215
    },
    "26": {
      "id": 26,
      "name": "Aubemont",
      "latitude": 45.557593,
      "longitude": -2.134507
    },
    "27": {
      "id": 27,
      "name": "Bellefond",
      "latitude": 44.649405,
      "longitude": 7.463841
    },
    "28": {
      "id": 28,
      "name": "Chanterac",
      "latitude": 48.002711,
      "longitude": 3.140529
    },
    "29": {
      "id": 29,
      "name": "Dompré",
      "latitude": 43.80602,
      "longitude": 4.724474
    },
    "30": {
      "id": 30,
      "name": "Etremont",
      "latitude": 43.737942,
      "longitude": 0.108812
    },
    "31": {
      "id": 31,
      "name": "Fontciel",
      "latitude": 51.007805,
      "longitude": 3.547997
    },
    "32": {
      "id": 32,
      "name": "Gradignac",
      "latitude": 47.201158,
      "longitude": 4.136908
    },
    "33": {
      "id": 33,
      "name": "Helleval",
      "latitude": 49.717097,
      "longitude": 5.343199
    },
    "34": {
      "id": 34,
      "name": "Issancourt",
      "latitude": 44.315623,
      "longitude": -4.476277
    },
    "35": {
      "id": 35,
      "name": "Jouvelle",
      "latitude": 45.075987,
      "longitude": -1.36582
    },
    "36": {
      "id": 36,
      "name": "Kerlaz",
      "latitude": 44.156649,
      "longitude": 7.546408
    },
    "37": {
      "id": 37,
      "name": "Lormières",
      "latitude": 50.012035,
      "longitude": -0.746252
    },
    "38": {
      "id": 38,
      "name": "Montclar",
      "latitude": 48.06786,
      "longitude": 0.322341
    },
    "39": {
      "id": 39,
      "name": "Noyers-sur-Loire",
      "latitude": 50.348019,
      "longitude": 1.156844
    },
    "40": {
      "id": 40,
      "name": "Orvalon",
      "latitude": 44.630945,
      "longitude": -1.644517
    },
    "41": {
      "id": 41,
      "name": "Plestin",
      "latitude": 47.24004,
      "longitude": -1.431811
    },
    "42": {
      "id": 42,
      "name": "Quissac-les-Bains",
      "latitude": 47.444357,
      "longitude": 6.951262
    },
    "43": {
      "id": 43,
      "name": "Rivazur",
      "latitude": 45.814724,
      "longitude": -2.004966
    },
    "44": {
      "id": 44,
      "name": "Sainte-Aurine",
      "latitude": 51.078331,
      "longitude": 1.825747
    },
    "45": {
      "id": 45,
      "name": "Tremières",
      "latitude": 43.100003,
      "longitude": -4.278064
    },
    "46": {
      "id": 46,
      "name": "Urcel",
      "latitude": 43.264912,
      "longitude": 3.382288
    },
    "47": {
      "id": 47,
      "name": "Viersac",
      "latitude": 49.270298,
      "longitude": 0.672512
    },
    "48": {
      "id": 48,
      "name": "Wervicourt",
      "latitude": 42.859044,
      "longitude": 0.137375
    },
    "49": {
      "id": 49,
      "name": "Yvigny",
      "latitude": 51.065868,
      "longitude": 2.084309
    },
    "50": {
      "id": 50,
      "name": "Aulnoy",
      "latitude": 50.84549,
      "longitude": 6.462292
    },
    "51": {
      "id": 51,
      "name": "Bréziers",
      "latitude": 42.401033,
      "longitude": 4.613528
    },
    "52": {
      "id": 52,
      "name": "Courcelles",
      "latitude": 48.299051,
      "longitude": 2.188008
    },
    "53": {
      "id": 53,
      "name": "Dangeac",
      "latitude": 44.648062,
      "longitude": 3.560696
    },
    "54": {
      "id": 54,
      "name": "Esnandes",
      "latitude": 43.281659,
      "longitude": 0.838901
    },
    "55": {
      "id": 55,
      "name": "Faverges",
      "latitude": 46.292769,
      "longitude": 7.69037
    },
    "56": {
      "id": 56,
      "name": "Gourdan",
      "latitude": 50.007506,
      "longitude": -1.423265
    },
    "57": {
      "id": 57,
      "name": "Hermival",
      "latitude": 46.705158,
      "longitude": -2.541795
    },
    "58": {
      "id": 58,
      "name": "Ingrande",
      "latitude": 50.331125,
      "longitude": 6.590845
    },
    "59": {
      "id": 59,
      "name": "Javennes",
      "latitude": 44.926314,
      "longitude": 3.534133
    },
    "60": {
      "id": 60,
      "name": "Belost-Val",
      "latitude": 49.889567,
      "longitude": 0.587157
    },
    "61": {
      "id": 61,
      "name": "Hautgran-sur-Mer",
      "latitude": 45.63476,
      "longitude": -1.268491
    },
    "62": {
      "id": 62,
      "name": "Lauyeu",
      "latitude": 49.460325,
      "longitude": -2.82256
    },
    "63": {
      "id": 63,
      "name": "Jorlan-la-Rivière",
      "latitude": 43.355121,
      "longitude": -3.226545
    },
    "64": {
      "id": 64,
      "name": "Trélau-la-Ville",
      "latitude": 43.36665,
      "longitude": 4.574655
    },
    "65": {
      "id": 65,
      "name": "Rosval-sur-Mer",
      "latitude": 50.294236,
      "longitude": -4.094298
    },
    "66": {
      "id": 66,
      "name": "Valsaint-la-Rivière",
      "latitude": 45.106919,
      "longitude": -2.679337
    },
    "67": {
      "id": 67,
      "name": "Wimtor-en-Forêt",
      "latitude": 47.643285,
      "longitude": 0.427933
    },
    "68": {
      "id": 68,
      "name": "Rosdom-les-Bains",
      "latitude": 45.330395,
      "longitude": 2.488833
    },
    "69": {
      "id": 69,
      "name": "Fontquen-en-Forêt",
      "latitude": 49.423707,
      "longitude": 4.651073
    },
    "70": {
      "id": 70,
      "name": "Serfont-le-Grand",
      "latitude": 50.885436,
      "longitude": -2.707792
    },
    "71": {
      "id": 71,
      "name": "Vernzel-Val",
      "latitude": 50.390507,
      "longitude": 6.756558
    },
    "72": {
      "id": 72,
      "name": "Orgran-la-Ville",
      "latitude": 48.160059,
      "longitude": 1.256799
    },
    "73": {
      "id": 73,
      "name": "Jusbeau-la-Ville",
      "latitude": 43.22065,
      "longitude": 0.998847
    },
    "74": {
      "id": 74,
      "name": "Norill-Val",
      "latitude": 49.972155,
      "longitude": -0.082513
    },
    "75": {
      "id": 75,
      "name": "Dorjus-la-Ville",
      "latitude": 43.042319,
      "longitude": -0.813684
    },
    "76": {
      "id": 76,
      "name": "Belwim-Val",
      "latitude": 43.191388,
      "longitude": -4.786251
    },
    "77": {
      "id": 77,
      "name": "Quentré-Val",
      "latitude": 47.553537,
      "longitude": 2.721077
    },
    "78": {
      "id": 78,
      "name": "Chalwey-la-Ville",
      "latitude": 46.580614,
      "longitude": -2.032449
    },
    "79": {
      "id": 79,
      "name": "Chalhaut-sur-Mer",
      "latitude": 43.729175,
      "longitude": 5.990415
    }
  };

export default cities;