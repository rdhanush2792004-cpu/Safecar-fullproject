export interface ChecklistCategory {
  id: string;
  titleKey: string;
  defaultTitle: string;
  items: { id: string; label: string }[];
}

export const CAR_LIST = [
  'Alto',
  'Swift',
  'Baleno',
  'Brezza',
  'Ertiga',
  'Grand Vitara',
  'Santro',
  'i20',
  'Creta',
  'Venue',
  'XUV700',
  'Thar',
  'Scorpio',
  'Innova',
  'Fortuner',
  'Glanza',
  'Sonet',
  'Seltos',
  'Harrier',
  'Safari',
  'Nexon',
  'Punch',
];

export const INTERIOR_TOTAL = 43;
export const EXTERIOR_TOTAL = 25;
export const PAPERWORK_TOTAL = 42;
export const ALL_CHECKLIST_TOTAL = INTERIOR_TOTAL + EXTERIOR_TOTAL + PAPERWORK_TOTAL; // 110

export const INTERIOR_CATEGORIES: ChecklistCategory[] = [
  {
    id: 'seats',
    titleKey: 'seats_upholstery',
    defaultTitle: '🚗 Seats & Upholstery',
    items: [
      { id: 'int_1', label: 'Seat fabric/leather condition' },
      { id: 'int_2', label: 'Excessive wear on driver seat' },
      { id: 'int_3', label: 'Seat foam sagging' },
      { id: 'int_4', label: 'Seat adjustment working' },
      { id: 'int_5', label: 'Seat belts condition' },
    ],
  },
  {
    id: 'dashboard',
    titleKey: 'interior_category_dashboard',
    defaultTitle: '🧼 Dashboard & Panels',
    items: [
      { id: 'int_6', label: 'Cracks on dashboard' },
      { id: 'int_7', label: 'Loose panels' },
      { id: 'int_8', label: 'Dashboard alignment' },
      { id: 'int_9', label: 'Sticky buttons' },
    ],
  },
  {
    id: 'ac',
    titleKey: 'interior_category_ac',
    defaultTitle: '❄️ Air Conditioning',
    items: [
      { id: 'int_10', label: 'AC cooling' },
      { id: 'int_11', label: 'Heater working' },
      { id: 'int_12', label: 'Airflow from vents' },
      { id: 'int_13', label: 'Strange smells' },
      { id: 'int_14', label: 'Display working' },
    ],
  },
  {
    id: 'electronics',
    titleKey: 'interior_category_electronics',
    defaultTitle: '🔊 Electronics',
    items: [
      { id: 'int_15', label: 'Touchscreen' },
      { id: 'int_16', label: 'Speakers clarity' },
      { id: 'int_17', label: 'Bluetooth/CarPlay' },
      { id: 'int_18', label: 'Reverse camera' },
      { id: 'int_19', label: 'Steering controls' },
    ],
  },
  {
    id: 'cluster',
    titleKey: 'interior_category_cluster',
    defaultTitle: '💡 Cluster',
    items: [
      { id: 'int_20', label: 'Warning lights' },
      { id: 'int_21', label: 'Odometer consistency' },
      { id: 'int_22', label: 'Speedometer accuracy' },
      { id: 'int_23', label: 'Backlight' },
    ],
  },
  {
    id: 'doors',
    titleKey: 'interior_category_doors',
    defaultTitle: '🚪 Doors & Locks',
    items: [
      { id: 'int_24', label: 'Power windows' },
      { id: 'int_25', label: 'Central locking' },
      { id: 'int_26', label: 'Door handles' },
      { id: 'int_27', label: 'Closing sound' },
    ],
  },
  {
    id: 'cleanliness',
    titleKey: 'interior_category_cleanliness',
    defaultTitle: '🧴 Cleanliness',
    items: [
      { id: 'int_28', label: 'Damp or moldy smell' },
      { id: 'int_29', label: 'Water damage' },
      { id: 'int_30', label: 'Mold under mats' },
      { id: 'int_31', label: 'Fuel or Chemical Smell' },
    ],
  },
  {
    id: 'storage',
    titleKey: 'interior_category_storage',
    defaultTitle: '🧳 Storage',
    items: [
      { id: 'int_32', label: 'Glove box' },
      { id: 'int_33', label: 'Cup holders' },
      { id: 'int_34', label: 'Center console' },
      { id: 'int_35', label: 'Boot lining' },
    ],
  },
  {
    id: 'safety',
    titleKey: 'interior_category_safety',
    defaultTitle: '🛑 Safety',
    items: [
      { id: 'int_36', label: 'Airbag indicators' },
      { id: 'int_37', label: 'Child lock' },
      { id: 'int_38', label: 'ISOFIX mounts' },
      { id: 'int_39', label: 'Pretensioners' },
    ],
  },
  {
    id: 'accessories',
    titleKey: 'interior_category_accessories',
    defaultTitle: '🔌 Accessories',
    items: [
      { id: 'int_40', label: 'Interior lights' },
      { id: 'int_41', label: 'USB ports' },
      { id: 'int_42', label: 'Sunroof controls' },
      { id: 'int_43', label: 'Power mirrors' },
    ],
  },
];

export const EXTERIOR_CATEGORIES: ChecklistCategory[] = [
  {
    id: 'body',
    titleKey: 'exterior_category_body',
    defaultTitle: '🚗 Body Panels & Paint',
    items: [
      { id: 'ext_1', label: 'Uneven paint color' },
      { id: 'ext_2', label: 'Scratches or dents' },
      { id: 'ext_3', label: 'Paint overspray' },
      { id: 'ext_4', label: 'Panel gaps misalignment' },
      { id: 'ext_5', label: 'Body ripple marks' },
    ],
  },
  {
    id: 'glass',
    titleKey: 'exterior_category_glass',
    defaultTitle: '🪟 Glass & Mirrors',
    items: [
      { id: 'ext_6', label: 'Windshield cracks' },
      { id: 'ext_7', label: 'Glass scratches' },
      { id: 'ext_8', label: 'Fogging inside glass' },
      { id: 'ext_9', label: 'Mirror condition' },
      { id: 'ext_10', label: 'Power mirror working' },
    ],
  },
  {
    id: 'lights',
    titleKey: 'exterior_category_lights',
    defaultTitle: '💡 Lights & Indicators',
    items: [
      { id: 'ext_11', label: 'Headlights brightness' },
      { id: 'ext_12', label: 'Fog lights' },
      { id: 'ext_13', label: 'Brake lights' },
      { id: 'ext_14', label: 'Indicators' },
      { id: 'ext_15', label: 'Moisture inside lights' },
    ],
  },
  {
    id: 'tires',
    titleKey: 'exterior_category_tires',
    defaultTitle: '🛞 Tyres & Wheels',
    items: [
      { id: 'ext_16', label: 'Tyre tread depth' },
      { id: 'ext_17', label: 'Uneven tyre wear' },
      { id: 'ext_18', label: 'Sidewall cracks' },
      { id: 'ext_19', label: 'Spare tyre' },
      { id: 'ext_20', label: 'Wheel bends' },
    ],
  },
  {
    id: 'ext_safety',
    titleKey: 'exterior_category_safety',
    defaultTitle: '🚨 Safety & Accessories',
    items: [
      { id: 'ext_21', label: 'Horn working' },
      { id: 'ext_22', label: 'Mud flaps' },
      { id: 'ext_23', label: 'Number plate' },
      { id: 'ext_24', label: 'Reflectors' },
      { id: 'ext_25', label: 'Sensor alignment' },
    ],
  },
];

export const PAPERWORK_CATEGORIES: ChecklistCategory[] = [
  {
    id: 'rc',
    titleKey: 'paper_category_rc',
    defaultTitle: '📄 Registration Certificate (RC)',
    items: [
      { id: 'pap_1', label: 'Owner name matches seller' },
      { id: 'pap_2', label: 'Registration & chassis match' },
      { id: 'pap_3', label: 'Engine number verified' },
      { id: 'pap_4', label: 'Vehicle class correct' },
      { id: 'pap_5', label: 'Fuel type correct' },
      { id: 'pap_6', label: 'Manufacturing year' },
      { id: 'pap_7', label: 'RC validity active' },
      { id: 'pap_8', label: 'No duplicate or altered RC' },
    ],
  },
  {
    id: 'insurance',
    titleKey: 'paper_category_insurance',
    defaultTitle: '🛡️ Insurance Policy',
    items: [
      { id: 'pap_9', label: 'Insurance is valid' },
      { id: 'pap_10', label: 'Policy type verified' },
      { id: 'pap_11', label: 'Policy expiry checked' },
      { id: 'pap_12', label: 'Engine & chassis match RC' },
      { id: 'pap_13', label: 'NCB status verified' },
      { id: 'pap_14', label: 'No fake policy' },
    ],
  },
  {
    id: 'puc',
    titleKey: 'paper_category_puc',
    defaultTitle: '🔧 Pollution (PUC)',
    items: [
      { id: 'pap_15', label: 'PUC certificate valid' },
      { id: 'pap_16', label: 'Emission values within limits' },
      { id: 'pap_17', label: 'Registration matches' },
    ],
  },
  {
    id: 'service',
    titleKey: 'paper_category_service',
    defaultTitle: '🧾 Service History',
    items: [
      { id: 'pap_18', label: 'Authorized records' },
      { id: 'pap_19', label: 'Regular intervals' },
      { id: 'pap_20', label: 'Major repairs disclosed' },
      { id: 'pap_21', label: 'Odometer consistency' },
      { id: 'pap_22', label: 'No rollback signs' },
    ],
  },
  {
    id: 'tax',
    titleKey: 'paper_category_tax',
    defaultTitle: '💰 Road Tax Receipt',
    items: [
      { id: 'pap_23', label: 'Lifetime tax paid' },
      { id: 'pap_24', label: 'State tax validity' },
      { id: 'pap_25', label: 'Interstate refund status' },
    ],
  },
  {
    id: 'loan',
    titleKey: 'paper_category_loan',
    defaultTitle: '🏦 Loan / Hypothecation (HP)',
    items: [
      { id: 'pap_26', label: 'HP removed from RC' },
      { id: 'pap_27', label: 'Bank NOC available' },
      { id: 'pap_28', label: 'Form 35 submitted' },
      { id: 'pap_29', label: 'No active loan' },
    ],
  },
  {
    id: 'ownership',
    titleKey: 'paper_category_ownership',
    defaultTitle: '🔄 Ownership Transfer',
    items: [
      { id: 'pap_30', label: 'Form 29 available' },
      { id: 'pap_31', label: 'Form 30 available' },
      { id: 'pap_32', label: 'Seller signature' },
      { id: 'pap_33', label: 'Buyer address proof' },
    ],
  },
  {
    id: 'accident',
    titleKey: 'paper_category_accident',
    defaultTitle: '🚨 Accident History',
    items: [
      { id: 'pap_34', label: 'Insurance claim history' },
      { id: 'pap_35', label: 'Structural damage disclosed' },
      { id: 'pap_36', label: 'No total loss record' },
    ],
  },
  {
    id: 'police',
    titleKey: 'paper_category_police',
    defaultTitle: '🔍 Police & Legal Clearance',
    items: [
      { id: 'pap_37', label: 'Vehicle not stolen' },
      { id: 'pap_38', label: 'No police cases' },
      { id: 'pap_39', label: 'Not blacklisted (VAHAN)' },
    ],
  },
  {
    id: 'keys',
    titleKey: 'paper_category_keys',
    defaultTitle: '🔑 Keys & Manuals',
    items: [
      { id: 'pap_40', label: 'Spare key available' },
      { id: 'pap_41', label: 'Owner manual' },
      { id: 'pap_42', label: 'Service booklet' },
    ],
  },
];
